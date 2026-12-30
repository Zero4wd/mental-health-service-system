package com.mentalhealth.mapper;

import com.mentalhealth.entity.AiChatMessage;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AiChatMessageMapper {
    @Insert("INSERT INTO ai_chat_message (session_id, user_id, role, content, created_at) VALUES (#{sessionId}, #{userId}, #{role}, #{content}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiChatMessage message);

    @Select("SELECT * FROM ai_chat_message WHERE session_id = #{sessionId} ORDER BY created_at ASC")
    List<AiChatMessage> findBySessionId(Long sessionId);

    @Select("SELECT COUNT(*) FROM ai_chat_message WHERE user_id = #{userId} AND DATE(created_at) = CURDATE()")
    int countTodayByUserId(Long userId);

    /** 查询某会话的最后一条消息（用于会话列表展示摘要） */
    @Select("SELECT * FROM ai_chat_message WHERE session_id = #{sessionId} ORDER BY created_at DESC, id DESC LIMIT 1")
    AiChatMessage findLastBySessionId(Long sessionId);
}
