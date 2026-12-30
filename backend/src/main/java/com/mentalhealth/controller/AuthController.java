package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.ForgotPasswordDTO;
import com.mentalhealth.dto.LoginDTO;
import com.mentalhealth.dto.RegisterDTO;
import com.mentalhealth.dto.ResetPasswordDTO;
import com.mentalhealth.dto.UpdatePasswordDTO;
import com.mentalhealth.entity.SysUser;
import com.mentalhealth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证模块
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 注册 */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    /** 登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    /** 登出 */
    @RoleRequired
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    /** 修改密码 */
    @RoleRequired
    @PostMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordDTO dto) {
        authService.updatePassword(dto);
        return Result.success();
    }

    /** 找回密码 - 发送验证码 */
    @PostMapping("/forgot-password")
    public Result<Map<String, Object>> forgotPassword(@Valid @RequestBody ForgotPasswordDTO dto) {
        return Result.success(authService.forgotPassword(dto));
    }

    /** 找回密码 - 校验验证码并重置 */
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        authService.resetPassword(dto);
        return Result.success();
    }

    /** 当前用户信息 */
    @RoleRequired
    @GetMapping("/me")
    public Result<SysUser> me() {
        return Result.success(authService.getCurrentUser());
    }

    /** 当前角色 */
    @RoleRequired
    @GetMapping("/role")
    public Result<String> role() {
        return Result.success(authService.getCurrentRole());
    }

    /** 当前用户ID（辅助接口） */
    @RoleRequired
    @GetMapping("/uid")
    public Result<Long> uid() {
        return Result.success(AuthContext.getUserId());
    }
}
