package com.mentalhealth.service;

import com.mentalhealth.dto.AiChatRequestDTO;
import com.mentalhealth.entity.AiChatMessage;
import com.mentalhealth.entity.AiChatSession;
import java.util.List;

public interface AiChatService {
    /** 创建新会话 */
    AiChatSession createSession(Long userId, String title);

    /** 发送消息并获取AI回复 */
    AiChatMessage chat(Long userId, AiChatRequestDTO dto);

    /** 获取用户的会话列表 */
    List<AiChatSession> getSessions(Long userId);

    /** 获取某会话的消息记录 */
    List<AiChatMessage> getMessages(Long userId, Long sessionId);

    /** 删除会话 */
    void deleteSession(Long userId, Long sessionId);

    /** 获取今日消息数（用于限流判断） */
    int getTodayMessageCount(Long userId);
}
