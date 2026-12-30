package com.mentalhealth.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 重点关注学生 Mapper
 */
@Mapper
public interface FocusStudentMapper {

    /** 手动标记重点关注（已存在则恢复为关注中并更新原因） */
    @Insert("INSERT INTO focus_student (student_id, counselor_id, reason, source, status, create_time, update_time) " +
            "VALUES (#{studentId}, #{counselorId}, #{reason}, 1, 1, NOW(), NOW()) " +
            "ON DUPLICATE KEY UPDATE status = 1, reason = #{reason}, update_time = NOW()")
    int mark(@Param("studentId") Long studentId, @Param("counselorId") Long counselorId, @Param("reason") String reason);

    /** 移出重点关注 */
    @Update("UPDATE focus_student SET status = 2, update_time = NOW() " +
            "WHERE student_id = #{studentId} AND counselor_id = #{counselorId}")
    int unmark(@Param("studentId") Long studentId, @Param("counselorId") Long counselorId);

    /** 某人是否被当前咨询师手动标记 */
    @Select("SELECT COUNT(*) FROM focus_student WHERE student_id = #{studentId} AND counselor_id = #{counselorId} AND status = 1")
    int countActive(@Param("studentId") Long studentId, @Param("counselorId") Long counselorId);

    /** 当前咨询师手动标记的重点关注学生（含基本信息） */
    @Select("SELECT u.id AS userId, u.username, u.nickname, u.real_name AS realName, u.phone, u.college, u.grade, " +
            "NULL AS riskLevel, NULL AS totalScore, NULL AS assessTime, " +
            "fs.reason AS focusReason, fs.create_time AS focusTime, 1 AS focusSource " +
            "FROM focus_student fs JOIN sys_user u ON fs.student_id = u.id " +
            "WHERE fs.counselor_id = #{counselorId} AND fs.status = 1 ORDER BY fs.create_time DESC")
    List<Map<String, Object>> selectManualFocus(@Param("counselorId") Long counselorId);

    /** 可标记的学生候选（与该咨询师有过预约的学生） */
    @Select("SELECT DISTINCT u.id AS userId, u.username, u.nickname, u.real_name AS realName, u.phone, u.college, u.grade " +
            "FROM appointment a JOIN sys_user u ON a.user_id = u.id " +
            "WHERE a.counselor_id = #{counselorId} AND a.status != 3 ORDER BY u.id")
    List<Map<String, Object>> selectCandidateStudents(@Param("counselorId") Long counselorId);
}
