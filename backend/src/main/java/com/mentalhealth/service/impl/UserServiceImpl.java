package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.dto.SysUserCreateDTO;
import com.mentalhealth.dto.UserUpdateDTO;
import com.mentalhealth.entity.SysRole;
import com.mentalhealth.entity.SysUser;
import com.mentalhealth.entity.SysUserRole;
import com.mentalhealth.mapper.SysRoleMapper;
import com.mentalhealth.mapper.SysUserMapper;
import com.mentalhealth.mapper.SysUserRoleMapper;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final LogService logService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(SysUserMapper sysUserMapper, SysRoleMapper sysRoleMapper,
                           SysUserRoleMapper sysUserRoleMapper, LogService logService) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.logService = logService;
    }

    @Override
    public SysUser getProfile(Long userId) {
        return sysUserMapper.selectById(userId);
    }

    @Override
    public void updateProfile(Long userId, UserUpdateDTO dto) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setNickname(dto.getNickname());
        user.setAvatar(dto.getAvatar());
        user.setGender(dto.getGender());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setCollege(dto.getCollege());
        user.setGrade(dto.getGrade());
        sysUserMapper.update(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(SysUserCreateDTO dto) {
        if (sysUserMapper.selectByUsername(dto.getUsername()) != null) {
            throw new BusinessException("用户名已被占用");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStudentNo(dto.getStudentNo());
        user.setCollege(dto.getCollege());
        user.setGrade(dto.getGrade());
        user.setGender(dto.getGender() != null ? dto.getGender() : 0);
        user.setStatus(1);
        sysUserMapper.insert(user);

        SysRole role = sysRoleMapper.selectByCode(dto.getRoleCode());
        if (role == null) {
            throw new BusinessException("角色编码不存在：" + dto.getRoleCode());
        }
        SysUserRole ur = new SysUserRole();
        ur.setUserId(user.getId());
        ur.setRoleId(role.getId());
        sysUserRoleMapper.insert(ur);
    }

    @Override
    public List<SysUser> listUsers(String roleCode, String keyword) {
        return sysUserMapper.selectAll(roleCode, keyword);
    }

    @Override
    public void updateUserByAdmin(Long id, SysUser user) {
        SysUser exist = sysUserMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("用户不存在");
        }
        user.setId(id);
        sysUserMapper.update(user);
        logService.add(null, "修改用户", "管理员修改用户ID=" + id, null);
    }
}
