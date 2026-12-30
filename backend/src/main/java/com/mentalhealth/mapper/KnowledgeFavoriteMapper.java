package com.mentalhealth.mapper;

import com.mentalhealth.entity.Knowledge;
import com.mentalhealth.entity.KnowledgeFavorite;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 科普文章收藏 Mapper
 */
@Mapper
public interface KnowledgeFavoriteMapper {

    /** 查询某用户对某文章是否已收藏 */
    @Select("SELECT COUNT(*) FROM knowledge_favorite WHERE user_id = #{userId} AND knowledge_id = #{knowledgeId}")
    int countByUserAndKnowledge(@Param("userId") Long userId, @Param("knowledgeId") Long knowledgeId);

    /** 新增收藏（已存在则忽略） */
    @Insert("INSERT IGNORE INTO knowledge_favorite (user_id, knowledge_id, create_time) VALUES (#{userId}, #{knowledgeId}, NOW())")
    int insert(KnowledgeFavorite favorite);

    /** 取消收藏 */
    @Delete("DELETE FROM knowledge_favorite WHERE user_id = #{userId} AND knowledge_id = #{knowledgeId}")
    int deleteByUserAndKnowledge(@Param("userId") Long userId, @Param("knowledgeId") Long knowledgeId);

    /** 我的收藏文章列表 */
    @Select("SELECT k.* FROM knowledge_favorite f JOIN knowledge k ON f.knowledge_id = k.id " +
            "WHERE f.user_id = #{userId} ORDER BY f.create_time DESC")
    List<Knowledge> selectFavoriteKnowledge(@Param("userId") Long userId);

    /** 收藏总数 */
    @Select("SELECT COUNT(*) FROM knowledge_favorite WHERE user_id = #{userId}")
    int countByUser(@Param("userId") Long userId);
}
