package com.mentalhealth.controller;

import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.AssessmentSubmitDTO;
import com.mentalhealth.entity.AssessmentRecord;
import com.mentalhealth.entity.Scale;
import com.mentalhealth.service.AssessmentService;
import com.mentalhealth.service.ScaleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生端 - 心理测评
 */
@RestController
@RequestMapping("/api/scale")
@RoleRequired
public class ScaleController {

    private final ScaleService scaleService;
    private final AssessmentService assessmentService;

    public ScaleController(ScaleService scaleService, AssessmentService assessmentService) {
        this.scaleService = scaleService;
        this.assessmentService = assessmentService;
    }

    /** 量表列表 */
    @GetMapping("/list")
    public Result<List<Scale>> list(@RequestParam(required = false) Integer type,
                                    @RequestParam(required = false) Integer status) {
        return Result.success(scaleService.list(type, status));
    }

    /** 量表详情（含题目） */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(scaleService.detailWithQuestions(id));
    }

    /** 提交测评 */
    @PostMapping("/submit")
    public Result<AssessmentRecord> submit(@Valid @RequestBody AssessmentSubmitDTO dto) {
        return Result.success(assessmentService.submit(com.mentalhealth.common.AuthContext.getUserId(), dto));
    }

    /** 我的测评记录 */
    @GetMapping("/records")
    public Result<Object> records(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size) {
        return Result.success(assessmentService.myRecords(com.mentalhealth.common.AuthContext.getUserId(), page, size));
    }

    /** 测评记录详情 */
    @GetMapping("/records/{id}")
    public Result<Map<String, Object>> recordDetail(@PathVariable Long id) {
        return Result.success(assessmentService.recordDetail(id));
    }

    /** 最近一次测评 */
    @GetMapping("/latest")
    public Result<AssessmentRecord> latest() {
        return Result.success(assessmentService.latest(com.mentalhealth.common.AuthContext.getUserId()));
    }
}
