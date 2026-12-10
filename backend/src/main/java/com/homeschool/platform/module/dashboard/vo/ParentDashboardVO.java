package com.homeschool.platform.module.dashboard.vo;

import com.homeschool.platform.module.organization.vo.EntityOptionVO;
import lombok.Data;

import java.util.List;

@Data
public class ParentDashboardVO {

    private Long childrenCount;
    private Long selectedStudentId;
    private String selectedStudentName;
    private String selectedStudentNo;
    private List<EntityOptionVO> children;
    private Long unreadNoticeCount;
    private Long pendingAssignmentCount;
    private ScoreHighlightVO latestScore;
    private LeaveHighlightVO latestLeave;
    private GrowthHighlightVO latestGrowth;
    private ReplyHighlightVO latestTeacherReply;
}

