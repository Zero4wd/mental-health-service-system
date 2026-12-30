package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.HelpRequestDTO;
import com.mentalhealth.entity.HelpRequest;
import com.mentalhealth.service.HelpService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端 - 紧急求助
 */
@RestController
@RequestMapping("/api/help")
@RoleRequired
public class HelpController {

    private final HelpService helpService;

    public HelpController(HelpService helpService) {
        this.helpService = helpService;
    }

    /** 提交求助 */
    @PostMapping("/submit")
    public Result<Void> submit(@Valid @RequestBody HelpRequestDTO dto) {
        helpService.submit(AuthContext.getUserId(), dto);
        return Result.success();
    }

    /** 我的求助记录 */
    @GetMapping("/my")
    public Result<List<HelpRequest>> my() {
        return Result.success(helpService.myRequests(AuthContext.getUserId()));
    }
}
