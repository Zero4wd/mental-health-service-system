package com.mentalhealth.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 浏览行为记录 Mapper
 */
@Mapper
public interface KnowledgeViewMapper {

    /** 记录一次浏览行为 */
    @Insert("INSERT INTO knowledge_view (user_id, knowledge_id, view_time) VALUES (#{userId}, #{knowledgeId}, NOW())")
    int insert(@Param("userId") Long userId, @Param("knowledgeId") Long knowledgeId);

    /** 最近 N 次浏览过的文章标签（倒序），用于构建浏览偏好 */
    @Select("SELECT k.tags FROM knowledge_view v JOIN knowledge k ON v.knowledge_id = k.id " +
            "WHERE v.user_id = #{userId} ORDER BY v.view_time DESC LIMIT #{limit}")
    List<String> selectRecentViewTags(@Param("userId") Long userId, @Param("limit") int limit);

    /** 我的浏览记录（最近 N 条，含文章信息） */
    // 浏览记录按文章去重：同一篇文章只保留最近一次浏览时间，避免列表被重复条目刷屏
    @Select("SELECT k.id AS knowledgeId, k.title AS title, k.tags AS tags, MAX(v.view_time) AS viewTime " +
            "FROM knowledge_view v JOIN knowledge k ON v.knowledge_id = k.id " +
            "WHERE v.user_id = #{userId} " +
            "GROUP BY k.id, k.title, k.tags " +
            "ORDER BY viewTime DESC LIMIT #{limit}")
    List<java.util.Map<String, Object>> selectMyViews(@Param("userId") Long userId, @Param("limit") int limit);

    /** 浏览次数（按用户） */
    @Select("SELECT COUNT(*) FROM knowledge_view WHERE user_id = #{userId}")
    int countByUser(@Param("userId") Long userId);
}
