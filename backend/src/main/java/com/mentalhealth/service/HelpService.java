package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 紧急求助服务
 */
public interface HelpService {

    void submit(Long userId, HelpRequestDTO dto);

    List<HelpRequest> myRequests(Long userId);

    PageResult<HelpRequest> listAll(Integer status, int page, int size);

    void process(Long handlerId, Long id, Integer status);
}
