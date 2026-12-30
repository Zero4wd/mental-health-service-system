package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 管理员服务：统计、角色、权限
 */
public interface AdminService {

    /** 服务统计总览 */
    Map<String, Object> statistics();

    /** 最近 N 天新增用户趋势 */
    List<Map<String, Object>> userTrend(int days);

    /** 风险分层分布（Level1-4 人数） */
    Map<String, Object> riskStats();

    /** 量表使用排行 */
    List<Map<String, Object>> scaleStats();

    List<SysRole> roles();

    List<SysPermission> permissions(Long roleId);

    void assignPermissions(Long roleId, List<Long> permissionIds);

    void saveLog(String action, String detail);
}
