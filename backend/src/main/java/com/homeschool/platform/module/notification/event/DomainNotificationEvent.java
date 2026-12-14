package com.homeschool.platform.module.notification.event;

public record DomainNotificationEvent(
        String type,
        String title,
        String content,
        String relatedType,
        Long relatedId,
        Long actorUserId,
        NotificationRecipientMode recipientMode,
        Long targetUserId,
        Long studentId,
        Long classId,
        Long gradeId,
        String scopeType) {
}

