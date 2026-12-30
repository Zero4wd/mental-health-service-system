package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 测评服务：提交、历史、详情
 */
public interface AssessmentService {

    AssessmentRecord submit(Long userId, AssessmentSubmitDTO dto);

    PageResult<AssessmentRecord> myRecords(Long userId, int page, int size);

    Map<String, Object> recordDetail(Long id);

    AssessmentRecord latest(Long userId);
}
