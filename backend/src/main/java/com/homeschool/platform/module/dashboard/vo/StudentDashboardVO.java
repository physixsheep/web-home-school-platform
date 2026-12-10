package com.homeschool.platform.module.dashboard.vo;

import lombok.Data;

@Data
public class StudentDashboardVO {

    private Long studentId;
    private String studentName;
    private String studentNo;
    private Long unreadNoticeCount;
    private Long pendingAssignmentCount;
    private Long pendingLeaveCount;
    private ScoreHighlightVO latestScore;
    private GrowthHighlightVO latestGrowth;
    private ReplyHighlightVO latestTeacherReply;
}

