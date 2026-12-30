package com.mentalhealth.service;

import com.mentalhealth.entity.AiPlan;
import com.mentalhealth.entity.AiPlanItem;
import java.util.List;

public interface AiPlanService {
    /** 获取我的成长计划（含任务列表） */
    AiPlan getMyPlan(Long userId);

    /** 生成/重新生成成长计划 */
    AiPlan generatePlan(Long userId, Integer cycleDays);

    /** 标记任务完成 */
    AiPlanItem completeItem(Long userId, Long itemId);

    /** 完成任务时触发知识/工具使用记录 */
    void recordItemCompletion(Long userId, Long itemId);
}
