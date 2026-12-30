package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.entity.*;
import com.mentalhealth.mapper.AiChatMessageMapper;
import com.mentalhealth.mapper.AiChatSessionMapper;
import com.mentalhealth.service.AssessmentService;
import com.mentalhealth.service.MoodService;
import com.mentalhealth.service.ToolService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 学生端 - 心理档案汇总（聚合测评/打卡/放松训练/AI心理对话数据）
 * 对应 FR-S20：学生可查看心理健康档案（聚合测评/打卡/放松/AI对话数据）
 */
@RestController
@RequestMapping("/api/archive")
@RoleRequired
public class ArchiveController {

    private final AssessmentService assessmentService;
    private final MoodService moodService;
    private final ToolService toolService;
    private final AiChatSessionMapper sessionMapper;
    private final AiChatMessageMapper messageMapper;

    public ArchiveController(AssessmentService assessmentService, MoodService moodService,
                             ToolService toolService, AiChatSessionMapper sessionMapper,
                             AiChatMessageMapper messageMapper) {
        this.assessmentService = assessmentService;
        this.moodService = moodService;
        this.toolService = toolService;
        this.sessionMapper = sessionMapper;
        this.messageMapper = messageMapper;
    }

    @GetMapping("/mine")
    public Result<Map<String, Object>> mine() {
        Long userId = AuthContext.getUserId();

        // ① 测评数据
        AssessmentRecord latest = assessmentService.latest(userId);
        List<AssessmentRecord> records = assessmentService.myRecords(userId, 1, 100).getList();

        // ② 心情打卡
        List<MoodCheckin> moods = moodService.history(userId, 1, 100).getList();
        List<Map<String, Object>> trend = moodService.trend(userId, 30);

        // ③ 放松训练使用记录
        List<ToolUseRecord> toolRecords = toolService.userToolRecords(userId, 1, 100);

        // ④ AI心理对话消息（来自 ai_chat_message 表）
        List<AiChatSession> sessions = sessionMapper.findByUserId(userId);
        List<AiChatMessage> allAiMessages = new ArrayList<>();
        if (sessions != null) {
            for (AiChatSession s : sessions) {
                allAiMessages.addAll(messageMapper.findBySessionId(s.getId()));
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("latestAssessment", latest);
        result.put("assessmentRecords", records);
        result.put("moodRecords", moods);
        result.put("moodTrend", trend);
        result.put("toolUseRecords", toolRecords);
        result.put("aiChatMessages", allAiMessages);
        result.put("aiChatCount", allAiMessages.size());
        result.put("aiSessionCount", sessions != null ? sessions.size() : 0);

        return Result.success(result);
    }
}
