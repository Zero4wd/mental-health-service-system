package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 心理测评量表服务
 */
public interface ScaleService {

    List<Scale> list(Integer type, Integer status);

    Scale detail(Long id);

    /** 量表详情（含题目） */
    Map<String, Object> detailWithQuestions(Long id);

    void create(Scale scale, List<ScaleQuestion> questions);

    void update(Scale scale);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}
