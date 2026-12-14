package com.homeschool.platform.module.notification.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NotificationRecipientMapper {

    @Select("""
            SELECT id
            FROM sys_user
            WHERE status = 'ENABLED' AND deleted = 0
            """)
    List<Long> selectAllEnabledUserIds();

    @Select("""
            SELECT DISTINCT user_id
            FROM (
                SELECT su.id AS user_id
                FROM student_class sc
                JOIN student st ON st.id = sc.student_id AND st.deleted = 0
                JOIN sys_user su ON su.id = st.user_id AND su.status = 'ENABLED'
                JOIN school_class c ON c.id = sc.class_id AND c.grade_id = #{gradeId}
                WHERE sc.status = 'CURRENT' AND sc.deleted = 0
                UNION
                SELECT pu.id AS user_id
                FROM student_class sc
                JOIN school_class c ON c.id = sc.class_id AND c.grade_id = #{gradeId}
                JOIN parent_student ps ON ps.student_id = sc.student_id
                    AND ps.status = 'ACTIVE'
                JOIN parent p ON p.id = ps.parent_id AND p.deleted = 0
                JOIN sys_user pu ON pu.id = p.user_id AND pu.status = 'ENABLED'
                WHERE sc.status = 'CURRENT' AND sc.deleted = 0
                UNION
                SELECT tu.id AS user_id
                FROM teacher_class tc
                JOIN school_class c ON c.id = tc.class_id AND c.grade_id = #{gradeId}
                JOIN teacher t ON t.id = tc.teacher_id AND t.deleted = 0
                JOIN sys_user tu ON tu.id = t.user_id AND tu.status = 'ENABLED'
                WHERE tc.status = 'ACTIVE' AND tc.deleted = 0
            ) recipients
            """)
    List<Long> selectGradeRecipientUserIds(@Param("gradeId") Long gradeId);

    @Select("""
            SELECT DISTINCT user_id
            FROM (
                SELECT su.id AS user_id
                FROM student_class sc
                JOIN student st ON st.id = sc.student_id AND st.deleted = 0
                JOIN sys_user su ON su.id = st.user_id AND su.status = 'ENABLED'
                WHERE sc.class_id = #{classId}
                  AND sc.status = 'CURRENT' AND sc.deleted = 0
                UNION
                SELECT pu.id AS user_id
                FROM parent_student ps
                JOIN student_class sc ON sc.student_id = ps.student_id
                    AND sc.class_id = #{classId}
                    AND sc.status = 'CURRENT' AND sc.deleted = 0
                JOIN parent p ON p.id = ps.parent_id AND p.deleted = 0
                JOIN sys_user pu ON pu.id = p.user_id AND pu.status = 'ENABLED'
                WHERE ps.status = 'ACTIVE'
                UNION
                SELECT tu.id AS user_id
                FROM teacher_class tc
                JOIN teacher t ON t.id = tc.teacher_id AND t.deleted = 0
                JOIN sys_user tu ON tu.id = t.user_id AND tu.status = 'ENABLED'
                WHERE tc.class_id = #{classId}
                  AND tc.status = 'ACTIVE' AND tc.deleted = 0
            ) recipients
            """)
    List<Long> selectClassRecipientUserIds(@Param("classId") Long classId);

    @Select("""
            SELECT DISTINCT user_id
            FROM (
                SELECT su.id AS user_id
                FROM student_class sc
                JOIN student st ON st.id = sc.student_id AND st.deleted = 0
                JOIN sys_user su ON su.id = st.user_id AND su.status = 'ENABLED'
                WHERE sc.class_id = #{classId}
                  AND sc.status = 'CURRENT' AND sc.deleted = 0
                UNION
                SELECT pu.id AS user_id
                FROM parent_student ps
                JOIN student_class sc ON sc.student_id = ps.student_id
                    AND sc.class_id = #{classId}
                    AND sc.status = 'CURRENT' AND sc.deleted = 0
                JOIN parent p ON p.id = ps.parent_id AND p.deleted = 0
                JOIN sys_user pu ON pu.id = p.user_id AND pu.status = 'ENABLED'
                WHERE ps.status = 'ACTIVE'
            ) recipients
            """)
    List<Long> selectClassStudentParentUserIds(@Param("classId") Long classId);

    @Select("""
            SELECT DISTINCT user_id
            FROM (
                SELECT su.id AS user_id
                FROM student st
                JOIN sys_user su ON su.id = st.user_id AND su.status = 'ENABLED'
                WHERE st.id = #{studentId} AND st.deleted = 0
                UNION
                SELECT pu.id AS user_id
                FROM parent_student ps
                JOIN parent p ON p.id = ps.parent_id AND p.deleted = 0
                JOIN sys_user pu ON pu.id = p.user_id AND pu.status = 'ENABLED'
                WHERE ps.student_id = #{studentId} AND ps.status = 'ACTIVE'
            ) recipients
            """)
    List<Long> selectStudentAndParentUserIds(@Param("studentId") Long studentId);

    @Select("""
            SELECT su.id
            FROM student st
            JOIN sys_user su ON su.id = st.user_id AND su.status = 'ENABLED'
            WHERE st.id = #{studentId} AND st.deleted = 0
            """)
    List<Long> selectStudentUserIds(@Param("studentId") Long studentId);

    @Select("""
            SELECT DISTINCT tu.id
            FROM teacher_class tc
            JOIN teacher t ON t.id = tc.teacher_id AND t.deleted = 0
            JOIN sys_user tu ON tu.id = t.user_id AND tu.status = 'ENABLED'
            WHERE tc.class_id = #{classId}
              AND tc.relation_type = 'HOMEROOM'
              AND tc.status = 'ACTIVE'
              AND tc.deleted = 0
            """)
    List<Long> selectHomeroomTeacherUserIds(@Param("classId") Long classId);

    @Select("""
            SELECT id
            FROM sys_user
            WHERE id = #{userId} AND status = 'ENABLED' AND deleted = 0
            """)
    List<Long> selectEnabledUserId(@Param("userId") Long userId);
}

