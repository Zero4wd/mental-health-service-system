package com.mentalhealth.service.impl;

import com.mentalhealth.entity.AiChatMessage;
import com.mentalhealth.entity.AiChatSession;
import com.mentalhealth.mapper.AiChatMessageMapper;
import com.mentalhealth.mapper.AiChatSessionMapper;
import com.mentalhealth.service.AiChatService;
import com.mentalhealth.service.AiGatewayService;
import com.mentalhealth.dto.AiChatRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiChatServiceImpl implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);

    private static final String SYSTEM_PROMPT = "你是「心晴」，一位温暖、专业的大学生心理陪伴助手。\n"
        + "你的服务对象是在校大学生。你的回复【必须始终使用简体中文】，无论用户使用中文、英文还是其他语言提问，"
        + "你都只能用简体中文作答——中文表达能让用户更容易理解与信任你。\n"
        + "禁止在回复中混入英文单词、英文句子或拼音缩写；确需提及专业心理学名词时，用中文表述即可"
        + "（如“认知行为疗法”“渐进式肌肉放松”），不要写成中英对照的形式。\n"
        + "回复要求：\n"
        + "1. 先共情、回应情绪，再给出可操作的建议，避免说教。\n"
        + "2. 建议分点列出，具体、可执行（如呼吸练习、时间管理、人际沟通小技巧），不要空泛。\n"
        + "3. 单次回复控制在 200~400 字，重点突出，不要啰嗦。\n"
        + "4. 不要使用 Markdown 加粗符号（如 **文字**）、井号标题或英文标点，直接用自然的中文分段与编号书写。\n"
        + "5. 你不是医生，不提供诊断或开药；当用户问题超出心理陪伴范围时，建议其寻求学校心理咨询中心或专业机构帮助。\n"
        + "6. 若用户表达自伤、轻生等危机想法，先稳定情绪、表达关心，再明确给出全国心理援助热线 400-161-9995，并强烈建议立即联系信任的人或拨打热线。";

    private static final Set<String> SENSITIVE_WORDS = Set.of(
        "self-harm", "suicide", "kill myself", "end my life",
        "dont want to live", "want to die", "end it all",
        // 中文危机词
        "自杀", "自伤", "伤害自己", "不想活", "不想活了", "活不下去", "轻生",
        "结束生命", "结束自己的生命", "一死了之", "不如死", "去死", "跳楼", "割腕"
    );

    @Autowired
    private AiChatSessionMapper sessionMapper;

    @Autowired
    private AiChatMessageMapper messageMapper;

    @Autowired
    private AiGatewayService gatewayService;

    @Override
    public AiChatSession createSession(Long userId, String title) {
        AiChatSession session = new AiChatSession();
        session.setUserId(userId);
        session.setTitle(title != null ? title : "New Session");

        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.insert(session);
        return session;
    }

    @Override
    public AiChatMessage chat(Long userId, AiChatRequestDTO dto) {
        AiChatSession session = sessionMapper.findById(dto.getSessionId());
        if (session == null || !session.getUserId().equals(userId)) {
            throw new RuntimeException("Session not found or access denied");
        }
        String content = dto.getContent().trim();
        if (content.isEmpty()) {
            throw new RuntimeException("Message content cannot be empty");
        }
        if (this.getTodayMessageCount(userId) >= gatewayService.getDailyLimit()) {
            throw new RuntimeException("Daily message limit reached");
        }
        boolean hasSensitive = SENSITIVE_WORDS.stream().anyMatch(content.toLowerCase()::contains);
        if (hasSensitive) {
            throw new RuntimeException("CRISIS_HOTLINE: If you are in danger, please call 400-161-9995 immediately.");
        }
        AiChatMessage userMsg = new AiChatMessage();
        userMsg.setSessionId(dto.getSessionId());
        userMsg.setUserId(userId);
        userMsg.setRole("user");
        userMsg.setContent(content);
        userMsg.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(userMsg);
        List<AiChatMessage> history = messageMapper.findBySessionId(dto.getSessionId());
        List<Map<String, String>> histMap = history.stream()
            .filter(m -> !"system".equals(m.getRole()))
            .map(m -> {
                Map<String, String> map = new HashMap<>();
                map.put("role", m.getRole());
                map.put("content", m.getContent());
                return map;
            })
            .collect(Collectors.toList());
        String reply = gatewayService.chat(SYSTEM_PROMPT, histMap, content);
        log.info("[AI Chat] userId={}, sessionId={}, userLen={}, replyLen={}",
            userId, dto.getSessionId(), content.length(), reply.length());
        AiChatMessage aiMsg = new AiChatMessage();
        aiMsg.setSessionId(dto.getSessionId());
        aiMsg.setUserId(userId);
        aiMsg.setRole("assistant");
        aiMsg.setContent(reply);
        aiMsg.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(aiMsg);
        String newTitle = history.size() <= 1 ? truncate(content, 20) : session.getTitle();
        session.setTitle(newTitle);
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.updateTitle(session);
        return aiMsg;
    }

    @Override
    public List<AiChatSession> getSessions(Long userId) {
        List<AiChatSession> sessions = sessionMapper.findByUserId(userId);
        // 为每个会话附带最后一条消息摘要，前端无需再逐个请求消息列表即可展示历史记录
        for (AiChatSession s : sessions) {
            AiChatMessage last = messageMapper.findLastBySessionId(s.getId());
            s.setLastMessage(last == null ? "" : truncate(last.getContent(), 50));
        }
        return sessions;
    }

    @Override
    public List<AiChatMessage> getMessages(Long userId, Long sessionId) {
        AiChatSession session = sessionMapper.findById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            return Collections.emptyList();
        }
        return messageMapper.findBySessionId(sessionId);
    }

    @Override
    public void deleteSession(Long userId, Long sessionId) {
        sessionMapper.deleteByIdAndUserId(sessionId, userId);
    }

    @Override
    public int getTodayMessageCount(Long userId) {
        return sessionMapper.countTodayMessages(userId);
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
