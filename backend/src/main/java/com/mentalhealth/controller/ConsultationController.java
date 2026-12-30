package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.MessageDTO;
import com.mentalhealth.entity.ConsultationMessage;
import com.mentalhealth.entity.ConsultationRecord;
import com.mentalhealth.service.ConsultationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生端 - 我的咨询与留言
 */
@RestController
@RequestMapping("/api/consultation")
@RoleRequired
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    /** 我的咨询记录 */
    @GetMapping("/my")
    public Result<PageResult<ConsultationRecord>> my(@RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        return Result.success(consultationService.myRecords(AuthContext.getUserId(), page, size));
    }

    /** 咨询详情（含留言） */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(consultationService.recordDetail(id));
    }

    /** 发送留言 */
    @PostMapping("/message")
    public Result<ConsultationMessage> message(@Valid @RequestBody MessageDTO dto) {
        return Result.success(consultationService.sendMessage(AuthContext.getUserId(), dto));
    }

    /** 咨询留言列表 */
    @GetMapping("/{id}/messages")
    public Result<List<ConsultationMessage>> messages(@PathVariable Long id) {
        return Result.success(consultationService.getMessages(id, AuthContext.getUserId(), AuthContext.getRole()));
    }

    /** 标记已读 */
    @PostMapping("/{id}/read")
    public Result<Void> read(@PathVariable Long id) {
        consultationService.markRead(id, AuthContext.getUserId(), AuthContext.getRole());
        return Result.success();
    }
}
