package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 回访服务
 */
public interface FollowUpService {

    /** 心理服务人员创建回访计划 */
    FollowUp create(Long counselorId, FollowUpDTO dto);

    PageResult<FollowUp> list(Long counselorId, Integer status, int page, int size);

    void updateStatus(Long id, Integer status);

    /** 到期/逾期回访提醒 */
    List<FollowUp> reminders(Long counselorId);

    /** 手动触发回访提醒 */
    FollowUp remind(Long counselorId, Long followUpId);
}
