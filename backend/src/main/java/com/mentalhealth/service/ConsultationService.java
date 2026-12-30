package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 咨询记录与留言服务
 */
public interface ConsultationService {

    /** 心理服务人员填写咨询记录 */
    ConsultationRecord saveRecord(Long counselorId, ConsultationSaveDTO dto);

    PageResult<ConsultationRecord> myRecords(Long userId, int page, int size);

    PageResult<ConsultationRecord> counselorRecords(Long counselorId, int page, int size);

    Map<String, Object> recordDetail(Long id);

    /** 发送留言（学生或心理服务人员） */
    ConsultationMessage sendMessage(Long userId, MessageDTO dto);

    /** 查询用户所有留言（档案聚合用） */
    List<ConsultationMessage> userMessages(Long userId, int page, int size);

    List<ConsultationMessage> getMessages(Long consultationId, Long userId, String role);

    void markRead(Long consultationId, Long userId, String role);
}
