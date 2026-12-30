package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.entity.SelfHelpTool;
import com.mentalhealth.service.ToolService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端 - 自助工具
 */
@RestController
@RequestMapping("/api/tool")
@RoleRequired
public class ToolController {

    private final ToolService toolService;

    public ToolController(ToolService toolService) {
        this.toolService = toolService;
    }

    /** 工具列表 */
    @GetMapping("/list")
    public Result<List<SelfHelpTool>> list(@RequestParam(required = false) Integer type) {
        return Result.success(toolService.list(type));
    }

    /** 工具详情 */
    @GetMapping("/{id}")
    public Result<SelfHelpTool> detail(@PathVariable Long id) {
        return Result.success(toolService.detail(id));
    }

    /** 记录工具使用（学生使用放松工具时调用） */
    @PostMapping("/use")
    public Result<Void> recordUse(@RequestParam Long toolId,
                                   @RequestParam(required = false) Integer duration) {
        toolService.recordUse(AuthContext.getUserId(), toolId, duration);
        return Result.success();
    }
}
