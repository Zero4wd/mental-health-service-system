package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 用户服务：个人资料维护
 */
public interface UserService {

    SysUser getProfile(Long userId);

    void updateProfile(Long userId, UserUpdateDTO dto);

    /** 管理员创建用户 */
    void createUser(SysUserCreateDTO dto);

    /** 管理员按条件查询用户 */
    List<SysUser> listUsers(String roleCode, String keyword);

    /** 管理员修改用户信息 */
    void updateUserByAdmin(Long id, SysUser user);
}
