package com.homeschool.platform.module.dashboard.vo;

import java.time.LocalDateTime;

public record LeaveHighlightVO(
        Long leaveId,
        String leaveType,
        String status,
        LocalDateTime startAt) {
}

