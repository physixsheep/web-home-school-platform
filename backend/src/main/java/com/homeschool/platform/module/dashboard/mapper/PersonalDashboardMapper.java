package com.homeschool.platform.module.dashboard.mapper;

import com.homeschool.platform.module.dashboard.vo.GrowthHighlightVO;
import com.homeschool.platform.module.dashboard.vo.LeaveHighlightVO;
import com.homeschool.platform.module.dashboard.vo.ReplyHighlightVO;
import com.homeschool.platform.module.dashboard.vo.ScoreHighlightVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PersonalDashboardMapper {

    @Select("""
            SELECT COUNT(*)
            FROM notice n
            WHERE n.deleted = 0
              AND n.status = 'PUBLISHED'
              AND (
                n.scope_type = 'ALL'
                OR (n.scope_type = 'CLASS' AND n.class_id = #{classId})
                OR (n.scope_type = 'GRADE' AND n.grade_id = #{gradeId})
              )
              AND NOT EXISTS (
                SELECT 1 FROM notice_read nr
                WHERE nr.notice_id = n.id AND nr.user_id = #{userId}
              )
            """)
    long countUnreadNotices(
            @Param("userId") Long userId,
            @Param("classId") Long classId,
            @Param("gradeId") Long gradeId);

    @Select("""
            SELECT COUNT(*)
            FROM assignment a
            WHERE a.deleted = 0
              AND a.status = 'PUBLISHED'
              AND a.class_id = #{classId}
              AND NOT EXISTS (
                SELECT 1 FROM assignment_submission s
                WHERE s.assignment_id = a.id
                  AND s.student_id = #{studentId}
                  AND s.status IN ('SUBMITTED', 'GRADED')
              )
            """)
    long countPendingAssignments(
            @Param("classId") Long classId,
            @Param("studentId") Long studentId);

    @Select("""
            SELECT COUNT(*)
            FROM leave_request
            WHERE student_id = #{studentId}
              AND status = 'PENDING'
              AND deleted = 0
            """)
    long countPendingLeaves(@Param("studentId") Long studentId);

    @Select("""
            SELECT e.id AS exam_id,
                   e.name AS exam_name,
                   e.exam_date,
                   SUM(s.score) AS total_score
            FROM score s
            JOIN examination e ON e.id = s.exam_id AND e.deleted = 0
            WHERE s.student_id = #{studentId}
              AND s.deleted = 0
              AND e.status = 'PUBLISHED'
            GROUP BY e.id, e.name, e.exam_date
            ORDER BY e.exam_date DESC, e.id DESC
            LIMIT 1
            """)
    ScoreHighlightVO selectLatestScore(@Param("studentId") Long studentId);

    @Select("""
            <script>
            SELECT gr.id AS record_id,
                   gr.title,
                   gr.category,
                   gr.occurred_at
            FROM growth_record gr
            WHERE gr.student_id = #{studentId}
              AND gr.deleted = 0
              <if test="parentOnly">AND gr.visible_to_parent = 1</if>
            ORDER BY gr.occurred_at DESC, gr.id DESC
            LIMIT 1
            </script>
            """)
    GrowthHighlightVO selectLatestGrowth(
            @Param("studentId") Long studentId,
            @Param("parentOnly") boolean parentOnly);

    @Select("""
            SELECT mr.message_id,
                   m.subject,
                   mr.content,
                   mr.created_at AS replied_at
            FROM message_reply mr
            JOIN interaction_message m ON m.id = mr.message_id AND m.deleted = 0
            WHERE m.sender_user_id = #{senderUserId}
              AND m.student_id = #{studentId}
              AND mr.replier_role = 'TEACHER'
            ORDER BY mr.created_at DESC, mr.id DESC
            LIMIT 1
            """)
    ReplyHighlightVO selectLatestTeacherReply(
            @Param("senderUserId") Long senderUserId,
            @Param("studentId") Long studentId);

    @Select("""
            SELECT id AS leave_id,
                   leave_type,
                   status,
                   start_at
            FROM leave_request
            WHERE student_id = #{studentId}
              AND deleted = 0
            ORDER BY start_at DESC, id DESC
            LIMIT 1
            """)
    LeaveHighlightVO selectLatestLeave(@Param("studentId") Long studentId);
}

