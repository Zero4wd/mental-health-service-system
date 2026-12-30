package com.mentalhealth.service.impl;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.CodeStore;
import com.mentalhealth.common.JwtUtil;
import com.mentalhealth.common.PasswordChangeTracker;
import com.mentalhealth.common.UserRole;
import com.mentalhealth.dto.ForgotPasswordDTO;
import com.mentalhealth.dto.LoginDTO;
import com.mentalhealth.dto.RegisterDTO;
import com.mentalhealth.dto.ResetPasswordDTO;
import com.mentalhealth.dto.UpdatePasswordDTO;
import com.mentalhealth.entity.SysRole;
import com.mentalhealth.entity.SysUser;
import com.mentalhealth.entity.SysUserRole;
import com.mentalhealth.mapper.SysRoleMapper;
import com.mentalhealth.mapper.SysUserMapper;
import com.mentalhealth.mapper.SysUserRoleMapper;
import com.mentalhealth.service.AuthService;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.SmsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 认证服务实现
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final JwtUtil jwtUtil;
    private final LogService logService;
    private final SmsService smsService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(SysUserMapper sysUserMapper, SysRoleMapper sysRoleMapper,
                           SysUserRoleMapper sysUserRoleMapper, JwtUtil jwtUtil, LogService logService,
                           SmsService smsService) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.jwtUtil = jwtUtil;
        this.logService = logService;
        this.smsService = smsService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        if (sysUserMapper.selectByUsername(dto.getUsername()) != null) {
            throw new BusinessException("用户名已被占用");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setStudentNo(dto.getStudentNo());
        user.setCollege(dto.getCollege());
        user.setGrade(dto.getGrade());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender() != null ? dto.getGender() : 0);
        user.setStatus(1);
        sysUserMapper.insert(user);

        // 默认分配学生角色
        SysRole studentRole = sysRoleMapper.selectByCode(UserRole.STUDENT);
        if (studentRole != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getId());
            ur.setRoleId(studentRole.getId());
            sysUserRoleMapper.insert(ur);
        }
        logService.add(user.getId(), "注册", "新用户注册：" + dto.getUsername(), null);
    }

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectByUsername(dto.getUsername());
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        List<String> roleCodes = sysUserRoleMapper.selectRoleCodesByUserId(user.getId());
        String role = roleCodes.isEmpty() ? UserRole.STUDENT : roleCodes.get(0);
        String token = jwtUtil.generateToken(user.getId(), role);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", role);
        data.put("user", user);
        logService.add(user.getId(), "登录", "用户登录", null);
        return data;
    }

    @Override
    public void logout() {
        Long userId = AuthContext.getUserId();
        if (userId != null) {
            logService.add(userId, "登出", "用户登出", null);
        }
    }

    @Override
    public void updatePassword(UpdatePasswordDTO dto) {
        Long userId = AuthContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || !passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.update(update);
        logService.add(userId, "修改密码", "用户修改密码", null);
    }

    @Override
    public Map<String, Object> forgotPassword(ForgotPasswordDTO dto) {
        if (dto.getAccount() == null || dto.getAccount().isBlank()) {
            throw new BusinessException("请输入账号");
        }
        if (!CodeStore.canSend(dto.getAccount(), 3, 5)) {
            throw new BusinessException("发送过于频繁，请稍后再试");
        }
        SysUser user = sysUserMapper.selectByUsername(dto.getAccount());
        if (user == null) {
            user = sysUserMapper.selectByPhone(dto.getAccount());
        }
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        // account 可能是用户名或手机号；发送短信需要真实手机号
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            throw new BusinessException("该账号未绑定手机号，请联系管理员重置密码");
        }
        // 生成 6 位数字验证码，有效期 10 分钟
        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        CodeStore.put(dto.getAccount(), code, 10);
        // 调用短信服务发送验证码（provider 在 application.yml 中配置）
        String smsError = smsService.sendVerifyCode(user.getPhone(), code);
        if (smsError != null) {
            throw new BusinessException("短信发送失败: " + smsError);
        }
        logService.add(user.getId(), "找回密码", "发送验证码至手机：" + maskPhone(user.getPhone()), null);
        Map<String, Object> result = new HashMap<>();
        result.put("expireSeconds", 600);
        return result;
    }

    @Override
    public void resetPassword(ResetPasswordDTO dto) {
        if (!CodeStore.verify(dto.getAccount(), dto.getCode())) {
            throw new BusinessException("验证码错误或已过期");
        }
        SysUser user = sysUserMapper.selectByUsername(dto.getAccount());
        if (user == null) {
            user = sysUserMapper.selectByPhone(dto.getAccount());
        }
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.update(update);
        CodeStore.remove(dto.getAccount());
        // 使该账号已签发 token 全部失效
        PasswordChangeTracker.mark(user.getId());
        logService.add(user.getId(), "重置密码", "账号重置密码", null);
    }

    @Override
    public SysUser getCurrentUser() {
        Long userId = AuthContext.getUserId();
        return sysUserMapper.selectById(userId);
    }

    @Override
    public String getCurrentRole() {
        return AuthContext.getRole();
    }

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return "***";
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
