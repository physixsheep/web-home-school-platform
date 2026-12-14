package com.homeschool.platform.module.notification.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.homeschool.platform.common.api.PageResponse;
import com.homeschool.platform.common.exception.BusinessException;
import com.homeschool.platform.module.notification.dto.NotificationQuery;
import com.homeschool.platform.module.notification.entity.Notification;
import com.homeschool.platform.module.notification.event.DomainNotificationEvent;
import com.homeschool.platform.module.notification.event.NotificationRecipientMode;
import com.homeschool.platform.module.notification.mapper.NotificationMapper;
import com.homeschool.platform.module.notification.mapper.NotificationRecipientMapper;
import com.homeschool.platform.module.notification.vo.NotificationVO;
import com.homeschool.platform.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationRecipientMapper recipientMapper;
    private final NotificationStreamService streamService;

    public NotificationService(
            NotificationMapper notificationMapper,
            NotificationRecipientMapper recipientMapper,
            NotificationStreamService streamService) {
        this.notificationMapper = notificationMapper;
        this.recipientMapper = recipientMapper;
        this.streamService = streamService;
    }

    public PageResponse<NotificationVO> page(
            NotificationQuery query,
            UserPrincipal principal) {
        IPage<Notification> source = notificationMapper.selectPage(
                new Page<>(query.normalizedPage(), query.normalizedSize()),
                Wrappers.<Notification>lambdaQuery()
                        .eq(Notification::getRecipientUserId, principal.getUserId())
                        .orderByDesc(Notification::getId));
        Page<NotificationVO> target = new Page<>(
                source.getCurrent(),
                source.getSize(),
                source.getTotal());
        target.setRecords(source.getRecords().stream().map(this::toVO).toList());
        return PageResponse.from(target);
    }

    public long unreadCount(UserPrincipal principal) {
        return notificationMapper.selectCount(
                Wrappers.<Notification>lambdaQuery()
                        .eq(Notification::getRecipientUserId, principal.getUserId())
                        .eq(Notification::getIsRead, 0));
    }

    @Transactional
    public void markRead(Long notificationId, UserPrincipal principal) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null
                || !notification.getRecipientUserId().equals(principal.getUserId())) {
            throw new BusinessException(404, "通知不存在");
        }
        if (Integer.valueOf(0).equals(notification.getIsRead())) {
            notification.setIsRead(1);
            notification.setReadAt(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
    }

    @Transactional
    public void markAllRead(UserPrincipal principal) {
        notificationMapper.update(
                null,
                Wrappers.<Notification>lambdaUpdate()
                        .set(Notification::getIsRead, 1)
                        .set(Notification::getReadAt, LocalDateTime.now())
                        .eq(Notification::getRecipientUserId, principal.getUserId())
                        .eq(Notification::getIsRead, 0));
    }

    @Transactional
    public void deliver(DomainNotificationEvent event) {
        List<Long> recipientIds = resolveRecipients(event);
        for (Long recipientId : new LinkedHashSet<>(recipientIds)) {
            if (recipientId == null || recipientId.equals(event.actorUserId())) {
                continue;
            }
            Notification notification = new Notification();
            notification.setRecipientUserId(recipientId);
            notification.setType(event.type());
            notification.setTitle(truncate(event.title(), 200));
            notification.setContent(truncate(event.content(), 1000));
            notification.setRelatedType(event.relatedType());
            notification.setRelatedId(event.relatedId());
            notification.setIsRead(0);
            notificationMapper.insert(notification);
            streamService.send(recipientId, toVO(notification));
        }
    }

    private List<Long> resolveRecipients(DomainNotificationEvent event) {
        return switch (event.recipientMode()) {
            case TARGET_USER -> recipientMapper.selectEnabledUserId(event.targetUserId());
            case CLASS_STUDENTS_PARENTS ->
                    recipientMapper.selectClassStudentParentUserIds(event.classId());
            case CLASS_STUDENTS_PARENTS_TEACHERS ->
                    recipientMapper.selectClassRecipientUserIds(event.classId());
            case HOMEROOM_TEACHERS ->
                    recipientMapper.selectHomeroomTeacherUserIds(event.classId());
            case STUDENT_AND_PARENTS ->
                    recipientMapper.selectStudentAndParentUserIds(event.studentId());
            case STUDENT_ONLY ->
                    recipientMapper.selectStudentUserIds(event.studentId());
            case NOTICE_SCOPE -> switch (event.scopeType()) {
                case "ALL" -> recipientMapper.selectAllEnabledUserIds();
                case "GRADE" -> recipientMapper.selectGradeRecipientUserIds(event.gradeId());
                case "CLASS" -> recipientMapper.selectClassRecipientUserIds(event.classId());
                default -> List.of();
            };
        };
    }

    private NotificationVO toVO(Notification notification) {
        NotificationVO result = new NotificationVO();
        result.setId(notification.getId());
        result.setType(notification.getType());
        result.setTitle(notification.getTitle());
        result.setContent(notification.getContent());
        result.setRelatedType(notification.getRelatedType());
        result.setRelatedId(notification.getRelatedId());
        result.setIsRead(notification.getIsRead());
        result.setReadAt(notification.getReadAt());
        result.setCreatedAt(notification.getCreatedAt());
        return result;
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}

