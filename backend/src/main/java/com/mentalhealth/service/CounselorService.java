package com.mentalhealth.service;

import java.util.List;
import java.util.Map;

/**
 * 心理服务人员端 - 工作台/重点关注/服务统计
 */
public interface CounselorService {

    /** 工作台：今日预约概览 + 待办 */
    Map<String, Object> dashboard(Long counselorId);

    /**
     * 重点关注学生列表
     * 来源一：四级风险分级自动生成（riskLevel>=3，不可手动移除）
     * 来源二：咨询师手动标记（可移出）
     */
    List<Map<String, Object>> focusStudents(Long counselorId);

    /** 手动标记重点关注 */
    void markFocus(Long counselorId, Long studentId, String reason);

    /** 移出重点关注（仅对人工标记生效） */
    void unmarkFocus(Long counselorId, Long studentId);

    /** 可手动标记的学生候选（与该咨询师有过预约的学生） */
    List<Map<String, Object>> focusCandidates(Long counselorId);

    /** 我的服务统计 */
    Map<String, Object> stats(Long counselorId);
}
