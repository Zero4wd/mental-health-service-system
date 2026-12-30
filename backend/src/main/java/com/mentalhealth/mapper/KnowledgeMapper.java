package com.mentalhealth.mapper;

import com.mentalhealth.entity.Knowledge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface KnowledgeMapper {
    Knowledge selectById(Long id);
    List<Knowledge> selectList(@Param("categoryId") Long categoryId, @Param("keyword") String keyword,
                              @Param("status") Integer status, @Param("offset") int offset, @Param("size") int size);
    long countList(@Param("categoryId") Long categoryId, @Param("keyword") String keyword,
                   @Param("status") Integer status);
    int incrementView(@Param("id") Long id);
    int insert(Knowledge knowledge);
    int update(Knowledge knowledge);
    int deleteById(Long id);
    long countAll();
    List<Knowledge> selectTopN(@Param("limit") int limit);

    /** 管理端统计：按分类统计文章数与浏览量 */
    List<Map<String, Object>> countGroupByCategory();
}
