package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.AiChatRequestDTO;
import com.mentalhealth.entity.AiChatMessage;
import com.mentalhealth.entity.AiChatSession;
import com.mentalhealth.service.AiChatService;
import com.mentalhealth.service.AiGatewayService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai/chat")
@RoleRequired
public class AiChatController {

    private final AiChatService chatService;
    private final AiGatewayService gatewayService;

    public AiChatController(AiChatService chatService, AiGatewayService gatewayService) {
        this.chatService = chatService;
        this.gatewayService = gatewayService;
    }

    /** 发送消息并获取AI回复 */
    @PostMapping
    public Result<AiChatMessage> chat(@Valid @RequestBody AiChatRequestDTO dto) {
        AiChatMessage reply = chatService.chat(AuthContext.getUserId(), dto);
        return Result.success(reply);
    }

    /** 创建新会话 */
    @PostMapping("/session")
    public Result<AiChatSession> createSession(@RequestBody(required = false) Map<String, String> body) {
        String title = body != null ? body.get("title") : null;
        AiChatSession session = chatService.createSession(AuthContext.getUserId(), title);
        return Result.success(session);
    }

    /** 获取我的会话列表 */
    @GetMapping("/sessions")
    public Result<List<AiChatSession>> sessions() {
        return Result.success(chatService.getSessions(AuthContext.getUserId()));
    }

    /** 获取某会话的消息 */
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<AiChatMessage>> messages(@PathVariable Long sessionId) {
        return Result.success(chatService.getMessages(AuthContext.getUserId(), sessionId));
    }

    /** 删除会话 */
    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(@PathVariable Long sessionId) {
        chatService.deleteSession(AuthContext.getUserId(), sessionId);
        return Result.success();
    }

    /** 获取今日消息数 */
    @GetMapping("/quota")
    public Result<Map<String, Object>> quota() {
        Long userId = AuthContext.getUserId();
        int used = chatService.getTodayMessageCount(userId);
        return Result.success(Map.of(
                "used", used,
                "limit", gatewayService.getDailyLimit(),
                // 供 App 判断 AI 模型是否已配置：false 表示当前走降级话术（预设建议）
                "modelReady", gatewayService.isModelCallable()));
    }
}
