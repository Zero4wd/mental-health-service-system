package com.mentalhealth.mapper;

import com.mentalhealth.entity.Recommendation;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * RecommendationMapper Mapper 接口
 */
@Mapper
public interface RecommendationMapper {


    int insert(Recommendation recommendation);

    List<Recommendation> selectByUser(Long userId);

    int deleteByUser(Long userId);
}
