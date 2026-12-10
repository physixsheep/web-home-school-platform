package com.homeschool.platform.module.dashboard.vo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ScoreHighlightVO(
        Long examId,
        String examName,
        LocalDate examDate,
        BigDecimal totalScore) {
}

