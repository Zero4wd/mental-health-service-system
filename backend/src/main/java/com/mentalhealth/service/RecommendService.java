package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 个性化推荐服务：规则加权 R=w1E+w2S+w3T+w4P
 */
public interface RecommendService {

    /** 生成个性化推荐并保存 */
    List<Recommendation> generate(Long userId);

    /** 查询我的推荐 */
    List<Recommendation> myRecommendations(Long userId);
}
