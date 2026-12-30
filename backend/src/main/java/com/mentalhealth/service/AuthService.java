package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 认证服务：注册、登录、登出、修改密码
 */
public interface AuthService {

    /** 注册（默认学生角色） */
    void register(RegisterDTO dto);

    /** 登录，返回 {token, user, role} */
    Map<String, Object> login(LoginDTO dto);

    void logout();

    void updatePassword(UpdatePasswordDTO dto);

    /** 找回密码 - 发送验证码，返回 {expireSeconds} */
    Map<String, Object> forgotPassword(ForgotPasswordDTO dto);

    /** 重置密码 */
    void resetPassword(ResetPasswordDTO dto);

    SysUser getCurrentUser();

    /** 当前用户角色编码 */
    String getCurrentRole();
}
