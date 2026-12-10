package com.homeschool.platform.module.dashboard.vo;

import java.time.LocalDate;

public record GrowthHighlightVO(
        Long recordId,
        String title,
        String category,
        LocalDate occurredAt) {
}

