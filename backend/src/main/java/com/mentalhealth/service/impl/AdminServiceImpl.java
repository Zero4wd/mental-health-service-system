package com.mentalhealth.service.impl;

import com.mentalhealth.entity.SysPermission;
import com.mentalhealth.entity.SysRole;
import com.mentalhealth.entity.SysRolePermission;
import com.mentalhealth.mapper.AppointmentMapper;
import com.mentalhealth.mapper.AssessmentRecordMapper;
import com.mentalhealth.mapper.HelpRequestMapper;
import com.mentalhealth.mapper.MoodCheckinMapper;
import com.mentalhealth.mapper.SysPermissionMapper;
import com.mentalhealth.mapper.SysRoleMapper;
import com.mentalhealth.mapper.SysRolePermissionMapper;
import com.mentalhealth.mapper.SysUserMapper;
import com.mentalhealth.service.AdminService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员服务实现：统计、角色、权限
 */
@Service
public class AdminServiceImpl implements AdminService {

    private final SysUserMapper sysUserMapper;
    private final MoodCheckinMapper moodCheckinMapper;
    private final AssessmentRecordMapper assessmentRecordMapper;
    private final AppointmentMapper appointmentMapper;
    private final HelpRequestMapper helpRequestMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    public AdminServiceImpl(SysUserMapper sysUserMapper, MoodCheckinMapper moodCheckinMapper,
                            AssessmentRecordMapper assessmentRecordMapper, AppointmentMapper appointmentMapper,
                            HelpRequestMapper helpRequestMapper, SysRoleMapper sysRoleMapper,
                            SysPermissionMapper sysPermissionMapper, SysRolePermissionMapper rolePermissionMapper) {
        this.sysUserMapper = sysUserMapper;
        this.moodCheckinMapper = moodCheckinMapper;
        this.assessmentRecordMapper = assessmentRecordMapper;
        this.appointmentMapper = appointmentMapper;
        this.helpRequestMapper = helpRequestMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysPermissionMapper = sysPermissionMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public Map<String, Object> statistics() {
        Map<String, Object> result = new HashMap<>();
        result.put("studentCount", sysUserMapper.countByRole("STUDENT"));
        result.put("counselorCount", sysUserMapper.countByRole("COUNSELOR"));
        result.put("adminCount", sysUserMapper.countByRole("ADMIN"));
        result.put("todayMoodCount", moodCheckinMapper.countToday(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
        result.put("assessmentCount", assessmentRecordMapper.countAll());
        result.put("appointmentCount", appointmentMapper.countAll(null));
        result.put("helpCount", helpRequestMapper.countAll(null));
        result.put("pendingHelpCount", helpRequestMapper.countAll(0));
        return result;
    }

    @Override
    public List<Map<String, Object>> userTrend(int days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1L);
        List<Map<String, Object>> rows = sysUserMapper.countByDateGroup(start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        Map<String, Long> byDate = new HashMap<>();
        for (Map<String, Object> row : rows) {
            byDate.put(String.valueOf(row.get("date")), (Long) row.get("cnt"));
        }
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            String key = d.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            Map<String, Object> item = new HashMap<>();
            item.put("date", key);
            item.put("count", byDate.getOrDefault(key, 0L));
            result.add(item);
        }
        return result;
    }

    @Override
    public List<SysRole> roles() {
        return sysRoleMapper.selectAll();
    }

    @Override
    public List<SysPermission> permissions(Long roleId) {
        return sysPermissionMapper.selectByRoleId(roleId);
    }

    @Override
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        rolePermissionMapper.deleteByRoleId(roleId);
        if (permissionIds != null) {
            for (Long permissionId : permissionIds) {
                SysRolePermission rp = new SysRolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(permissionId);
                rolePermissionMapper.insert(rp);
            }
        }
    }

    @Override
    public Map<String, Object> riskStats() {
        Map<String, Object> result = new HashMap<>();
        result.put("level1", assessmentRecordMapper.countByRiskLevel(1));
        result.put("level2", assessmentRecordMapper.countByRiskLevel(2));
        result.put("level3", assessmentRecordMapper.countByRiskLevel(3));
        result.put("level4", assessmentRecordMapper.countByRiskLevel(4));
        return result;
    }

    @Override
    public List<Map<String, Object>> scaleStats() {
        return assessmentRecordMapper.countGroupByScale();
    }

    @Override
    public void saveLog(String action, String detail) {
        // 由 LogService 承载，此处保留空实现保证接口完整
    }
}
