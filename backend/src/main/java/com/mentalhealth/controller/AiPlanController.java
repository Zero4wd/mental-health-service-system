package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.AiPlanGenerateDTO;
import com.mentalhealth.entity.AiPlan;
import com.mentalhealth.entity.AiPlanItem;
import com.mentalhealth.service.AiPlanService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/plan")
@RoleRequired
public class AiPlanController {

    private final AiPlanService planService;

    public AiPlanController(AiPlanService planService) {
        this.planService = planService;
    }

    /** 获取我的成长计划（无则返回null） */
    @GetMapping("/my")
    public Result<AiPlan> myPlan() {
        AiPlan plan = planService.getMyPlan(AuthContext.getUserId());
        return Result.success(plan);
    }

    /** 生成/重新生成成长计划 */
    @PostMapping("/regenerate")
    public Result<AiPlan> regenerate(@RequestBody(required = false) AiPlanGenerateDTO dto) {
        Integer cycleDays = dto != null ? dto.getCycleDays() : null;
        AiPlan plan = planService.generatePlan(AuthContext.getUserId(), cycleDays);
        return Result.success(plan);
    }

    /** 标记任务完成 */
    @PostMapping("/item/{itemId}/complete")
    public Result<AiPlanItem> completeItem(@PathVariable Long itemId) {
        Long userId = AuthContext.getUserId();
        planService.completeItem(userId, itemId);
        planService.recordItemCompletion(userId, itemId);
        return Result.success(null);
    }
}
