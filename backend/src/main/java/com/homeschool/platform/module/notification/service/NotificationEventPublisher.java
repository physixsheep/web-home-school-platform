package com.homeschool.platform.module.notification.service;

import com.homeschool.platform.module.assignment.entity.Assignment;
import com.homeschool.platform.module.assignment.entity.AssignmentSubmission;
import com.homeschool.platform.module.growth.entity.GrowthRecord;
import com.homeschool.platform.module.interaction.entity.InteractionMessage;
import com.homeschool.platform.module.leave.entity.LeaveRequest;
import com.homeschool.platform.module.notice.entity.Notice;
import com.homeschool.platform.module.notification.event.DomainNotificationEvent;
import com.homeschool.platform.module.notification.event.NotificationRecipientMode;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class NotificationEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public NotificationEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void noticePublished(Long actorUserId, Notice notice) {
        publish(new DomainNotificationEvent(
                "NOTICE_PUBLISHED",
                "收到新通知",
                notice.getTitle(),
                "NOTICE",
                notice.getId(),
                actorUserId,
                NotificationRecipientMode.NOTICE_SCOPE,
                null,
                null,
                notice.getClassId(),
                notice.getGradeId(),
                notice.getScopeType()));
    }

    public void assignmentPublished(Long actorUserId, Assignment assignment) {
        publish(new DomainNotificationEvent(
                "ASSIGNMENT_PUBLISHED",
                "收到新作业",
                assignment.getTitle(),
                "ASSIGNMENT",
                assignment.getId(),
                actorUserId,
                NotificationRecipientMode.CLASS_STUDENTS_PARENTS,
                null,
                null,
                assignment.getClassId(),
                null,
                null));
    }

    public void assignmentGraded(
            Long actorUserId,
            Assignment assignment,
            AssignmentSubmission submission) {
        publish(new DomainNotificationEvent(
                "ASSIGNMENT_GRADED",
                "作业已批改",
                assignment.getTitle(),
                "ASSIGNMENT",
                assignment.getId(),
                actorUserId,
                NotificationRecipientMode.STUDENT_AND_PARENTS,
                null,
                submission.getStudentId(),
                assignment.getClassId(),
                null,
                null));
    }

    public void assignmentReturned(
            Long actorUserId,
            Assignment assignment,
            AssignmentSubmission submission) {
        publish(new DomainNotificationEvent(
                "ASSIGNMENT_RETURNED",
                "作业被退回",
                assignment.getTitle(),
                "ASSIGNMENT",
                assignment.getId(),
                actorUserId,
                NotificationRecipientMode.STUDENT_AND_PARENTS,
                null,
                submission.getStudentId(),
                assignment.getClassId(),
                null,
                null));
    }

    public void leaveSubmitted(Long actorUserId, LeaveRequest leave) {
        publish(new DomainNotificationEvent(
                "LEAVE_SUBMITTED",
                "收到新的请假申请",
                "有一条待审批请假需要处理",
                "LEAVE",
                leave.getId(),
                actorUserId,
                NotificationRecipientMode.HOMEROOM_TEACHERS,
                null,
                leave.getStudentId(),
                leave.getClassId(),
                null,
                null));
    }

    public void leaveDecided(Long actorUserId, LeaveRequest leave, String decision) {
        publish(new DomainNotificationEvent(
                "APPROVED".equals(decision) ? "LEAVE_APPROVED" : "LEAVE_REJECTED",
                "APPROVED".equals(decision) ? "请假已批准" : "请假已驳回",
                "请假审批结果已更新",
                "LEAVE",
                leave.getId(),
                actorUserId,
                NotificationRecipientMode.STUDENT_AND_PARENTS,
                null,
                leave.getStudentId(),
                leave.getClassId(),
                null,
                null));
    }

    public void messageReplied(
            Long actorUserId,
            InteractionMessage message,
            Long targetUserId,
            String replyContent) {
        publish(new DomainNotificationEvent(
                "MESSAGE_REPLIED",
                "收到新的家校留言回复",
                replyContent,
                "MESSAGE",
                message.getId(),
                actorUserId,
                NotificationRecipientMode.TARGET_USER,
                targetUserId,
                message.getStudentId(),
                message.getClassId(),
                null,
                null));
    }

    public void growthCreated(Long actorUserId, GrowthRecord record) {
        publish(new DomainNotificationEvent(
                "GROWTH_RECORD_CREATED",
                "成长档案有新的记录",
                record.getTitle(),
                "GROWTH",
                record.getId(),
                actorUserId,
                Integer.valueOf(1).equals(record.getVisibleToParent())
                        ? NotificationRecipientMode.STUDENT_AND_PARENTS
                        : NotificationRecipientMode.STUDENT_ONLY,
                null,
                record.getStudentId(),
                record.getClassId(),
                null,
                null));
    }

    private void publish(DomainNotificationEvent event) {
        eventPublisher.publishEvent(event);
    }
}

