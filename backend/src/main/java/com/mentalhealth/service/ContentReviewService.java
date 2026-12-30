package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 内容审核服务
 */
public interface ContentReviewService {

    List<ContentReview> list(Integer status);

    void review(Long reviewerId, Long id, Integer status, String comment);
}
