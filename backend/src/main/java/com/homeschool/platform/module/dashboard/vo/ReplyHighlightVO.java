package com.homeschool.platform.module.dashboard.vo;

import java.time.LocalDateTime;

public record ReplyHighlightVO(
        Long messageId,
        String subject,
        String content,
        LocalDateTime repliedAt) {
}

