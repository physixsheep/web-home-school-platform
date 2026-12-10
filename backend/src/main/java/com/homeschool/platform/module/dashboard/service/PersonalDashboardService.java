package com.homeschool.platform.module.dashboard.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.homeschool.platform.common.exception.BusinessException;
import com.homeschool.platform.module.dashboard.mapper.PersonalDashboardMapper;
import com.homeschool.platform.module.dashboard.vo.ParentDashboardVO;
import com.homeschool.platform.module.dashboard.vo.StudentDashboardVO;
import com.homeschool.platform.module.organization.entity.Parent;
import com.homeschool.platform.module.organization.entity.ParentStudent;
import com.homeschool.platform.module.organization.entity.SchoolClass;
import com.homeschool.platform.module.organization.entity.Student;
import com.homeschool.platform.module.organization.entity.StudentClass;
import com.homeschool.platform.module.organization.mapper.ParentMapper;
import com.homeschool.platform.module.organization.mapper.ParentStudentMapper;
import com.homeschool.platform.module.organization.mapper.SchoolClassMapper;
import com.homeschool.platform.module.organization.mapper.StudentClassMapper;
import com.homeschool.platform.module.organization.mapper.StudentMapper;
import com.homeschool.platform.module.organization.vo.EntityOptionVO;
import com.homeschool.platform.module.user.entity.SysUser;
import com.homeschool.platform.module.user.mapper.SysUserMapper;
import com.homeschool.platform.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PersonalDashboardService {

    private final PersonalDashboardMapper dashboardMapper;
    private final StudentMapper studentMapper;
    private final StudentClassMapper studentClassMapper;
    private final SchoolClassMapper schoolClassMapper;
    private final ParentMapper parentMapper;
    private final ParentStudentMapper parentStudentMapper;
    private final SysUserMapper userMapper;

    public PersonalDashboardService(
            PersonalDashboardMapper dashboardMapper,
            StudentMapper studentMapper,
            StudentClassMapper studentClassMapper,
            SchoolClassMapper schoolClassMapper,
            ParentMapper parentMapper,
            ParentStudentMapper parentStudentMapper,
            SysUserMapper userMapper) {
        this.dashboardMapper = dashboardMapper;
        this.studentMapper = studentMapper;
        this.studentClassMapper = studentClassMapper;
        this.schoolClassMapper = schoolClassMapper;
        this.parentMapper = parentMapper;
        this.parentStudentMapper = parentStudentMapper;
        this.userMapper = userMapper;
    }

    public StudentDashboardVO studentDashboard(UserPrincipal principal) {
        Student student = studentMapper.selectOne(
                Wrappers.<Student>lambdaQuery()
                        .eq(Student::getUserId, principal.getUserId()));
        if (student == null) {
            throw new BusinessException(403, "学生档案不存在");
        }
        SysUser user = userMapper.selectById(student.getUserId());
        StudentClass current = currentClass(student.getId());
        SchoolClass schoolClass = current == null
                ? null
                : schoolClassMapper.selectById(current.getClassId());

        StudentDashboardVO dashboard = new StudentDashboardVO();
        dashboard.setStudentId(student.getId());
        dashboard.setStudentName(user == null ? student.getStudentNo() : user.getRealName());
        dashboard.setStudentNo(student.getStudentNo());
        if (schoolClass == null) {
            dashboard.setUnreadNoticeCount(0L);
            dashboard.setPendingAssignmentCount(0L);
        } else {
            dashboard.setUnreadNoticeCount(dashboardMapper.countUnreadNotices(
                    principal.getUserId(),
                    schoolClass.getId(),
                    schoolClass.getGradeId()));
            dashboard.setPendingAssignmentCount(dashboardMapper.countPendingAssignments(
                    schoolClass.getId(),
                    student.getId()));
        }
        dashboard.setPendingLeaveCount(dashboardMapper.countPendingLeaves(student.getId()));
        dashboard.setLatestScore(dashboardMapper.selectLatestScore(student.getId()));
        dashboard.setLatestGrowth(dashboardMapper.selectLatestGrowth(student.getId(), false));
        dashboard.setLatestTeacherReply(dashboardMapper.selectLatestTeacherReply(
                principal.getUserId(),
                student.getId()));
        return dashboard;
    }

    public ParentDashboardVO parentDashboard(Long requestedStudentId, UserPrincipal principal) {
        Parent parent = parentMapper.selectOne(
                Wrappers.<Parent>lambdaQuery()
                        .eq(Parent::getUserId, principal.getUserId()));
        if (parent == null) {
            throw new BusinessException(403, "家长档案不存在");
        }
        List<ParentStudent> bindings = parentStudentMapper.selectList(
                Wrappers.<ParentStudent>lambdaQuery()
                        .eq(ParentStudent::getParentId, parent.getId())
                        .eq(ParentStudent::getStatus, "ACTIVE")
                        .orderByAsc(ParentStudent::getId));

        ParentDashboardVO dashboard = new ParentDashboardVO();
        dashboard.setChildrenCount((long) bindings.size());
        List<EntityOptionVO> children = children(bindings);
        dashboard.setChildren(children);
        if (bindings.isEmpty()) {
            dashboard.setUnreadNoticeCount(0L);
            dashboard.setPendingAssignmentCount(0L);
            return dashboard;
        }

        Long selectedStudentId = requestedStudentId;
        if (selectedStudentId == null) {
            selectedStudentId = bindings.get(0).getStudentId();
        }
        Long selectedId = selectedStudentId;
        boolean bound = bindings.stream()
                .anyMatch(item -> item.getStudentId().equals(selectedId));
        if (!bound) {
            throw new BusinessException(403, "只能查看本人绑定孩子的首页信息");
        }

        Student student = studentMapper.selectById(selectedStudentId);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        SysUser user = userMapper.selectById(student.getUserId());
        dashboard.setSelectedStudentId(student.getId());
        dashboard.setSelectedStudentName(
                user == null ? student.getStudentNo() : user.getRealName());
        dashboard.setSelectedStudentNo(student.getStudentNo());

        StudentClass current = currentClass(student.getId());
        SchoolClass schoolClass = current == null
                ? null
                : schoolClassMapper.selectById(current.getClassId());
        if (schoolClass == null) {
            dashboard.setUnreadNoticeCount(0L);
            dashboard.setPendingAssignmentCount(0L);
        } else {
            dashboard.setUnreadNoticeCount(dashboardMapper.countUnreadNotices(
                    principal.getUserId(),
                    schoolClass.getId(),
                    schoolClass.getGradeId()));
            dashboard.setPendingAssignmentCount(dashboardMapper.countPendingAssignments(
                    schoolClass.getId(),
                    student.getId()));
        }
        dashboard.setLatestScore(dashboardMapper.selectLatestScore(student.getId()));
        dashboard.setLatestLeave(dashboardMapper.selectLatestLeave(student.getId()));
        dashboard.setLatestGrowth(dashboardMapper.selectLatestGrowth(student.getId(), true));
        dashboard.setLatestTeacherReply(dashboardMapper.selectLatestTeacherReply(
                principal.getUserId(),
                student.getId()));
        return dashboard;
    }

    private List<EntityOptionVO> children(List<ParentStudent> bindings) {
        List<EntityOptionVO> result = new ArrayList<>();
        for (ParentStudent binding : bindings) {
            Student student = studentMapper.selectById(binding.getStudentId());
            if (student == null) {
                continue;
            }
            SysUser user = userMapper.selectById(student.getUserId());
            StudentClass current = currentClass(student.getId());
            String classText = "";
            if (current != null) {
                SchoolClass schoolClass = schoolClassMapper.selectById(current.getClassId());
                if (schoolClass != null) {
                    classText = schoolClass.getAcademicYear();
                }
            }
            result.add(new EntityOptionVO(
                    student.getId(),
                    user == null ? student.getStudentNo() : user.getRealName(),
                    student.getStudentNo() + (classText.isBlank() ? "" : " · " + classText)));
        }
        return result;
    }

    private StudentClass currentClass(Long studentId) {
        return studentClassMapper.selectOne(
                Wrappers.<StudentClass>lambdaQuery()
                        .eq(StudentClass::getStudentId, studentId)
                        .eq(StudentClass::getStatus, "CURRENT")
                        .last("LIMIT 1"));
    }
}

