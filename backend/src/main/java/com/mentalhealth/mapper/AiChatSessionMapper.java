package com.mentalhealth.mapper;

import com.mentalhealth.entity.AiChatSession;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AiChatSessionMapper {
    @Insert("INSERT INTO ai_chat_session (user_id, title, created_at, updated_at) VALUES (#{userId}, #{title}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiChatSession session);

    @Select("SELECT * FROM ai_chat_session WHERE user_id = #{userId} ORDER BY updated_at DESC")
    List<AiChatSession> findByUserId(Long userId);

    @Select("SELECT * FROM ai_chat_session WHERE id = #{id} AND user_id = #{userId}")
    AiChatSession findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Select("SELECT * FROM ai_chat_session WHERE id = #{id}")
    AiChatSession findById(Long id);

    @Update("UPDATE ai_chat_session SET title = #{title}, updated_at = NOW() WHERE id = #{id}")
    int updateTitle(AiChatSession session);

    @Delete("DELETE FROM ai_chat_session WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM ai_chat_message WHERE user_id = #{userId} AND DATE(created_at) = CURDATE()")
    int countTodayMessages(Long userId);
}
