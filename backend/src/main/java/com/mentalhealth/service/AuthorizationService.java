package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 数据授权服务
 */
public interface AuthorizationService {

    /** 学生设置/取消授权 */
    void setAuthorization(Long userId, DataAuthorizationDTO dto);

    /** 我的授权记录 */
    List<DataAuthorization> myAuthorizations(Long userId);

    /** 心理服务人员查看已授权学生 */
    List<Long> authorizedUserIds(Long counselorId);

    /** 心理服务人员获取指定学生可访问数据（测评+打卡），仅返回 authorized=1 的数据 */
    Map<String, Object> studentData(Long counselorId, Long studentId);

    /** 指定学生对指定心理服务人员的授权类型集合 */
    List<Integer> authorizedTypes(Long userId, Long counselorId);
}
