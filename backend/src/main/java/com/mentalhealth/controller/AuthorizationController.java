package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.DataAuthorizationDTO;
import com.mentalhealth.entity.DataAuthorization;
import com.mentalhealth.service.AuthorizationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端 - 数据授权
 */
@RestController
@RequestMapping("/api/authorization")
@RoleRequired
public class AuthorizationController {

    private final AuthorizationService authorizationService;

    public AuthorizationController(AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    /** 设置/取消授权 */
    @PostMapping("/set")
    public Result<Void> set(@Valid @RequestBody DataAuthorizationDTO dto) {
        if (dto.getCounselorId() == null) {
            return Result.error(400, "counselorId 不能为空");
        }
        if (dto.getDataType() == null) {
            return Result.error(400, "dataType 不能为空");
        }
        authorizationService.setAuthorization(AuthContext.getUserId(), dto);
        return Result.success();
    }

    /** 我的授权记录 */
    @GetMapping("/my")
    public Result<List<DataAuthorization>> my() {
        return Result.success(authorizationService.myAuthorizations(AuthContext.getUserId()));
    }
}
