package com.mentalhealth.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mentalhealth.entity.SysConfig;
import com.mentalhealth.mapper.SysConfigMapper;
import com.mentalhealth.service.AiGatewayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.*;
import java.util.*;

@Service
public class AiGatewayServiceImpl implements AiGatewayService {
    private static final Logger log = LoggerFactory.getLogger(AiGatewayServiceImpl.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final SysConfigMapper configMapper;
    @Value("${ai.base-url:https://api.chatanywhere.cn/v1}")
    private String baseUrl;
    @Value("${ai.api-key:}")
    private String apiKey;
    @Value("${ai.model:gpt-3.5-turbo}")
    private String model;
    @Value("${ai.timeout:30}")
    private int timeout;
    @Value("${ai.max-token:1000}")
    private int maxToken;
    @Value("${ai.daily-limit:20}")
    private int dailyLimit;
    @Value("${ai.enabled:false}")
    private boolean enabled;

    public AiGatewayServiceImpl(SysConfigMapper configMapper) {
        this.configMapper = configMapper;
    }

    /**
     * 优先读 sys_config 的 ai.*（管理员后台实时配置），缺省回退到 application.yml 的 @Value（含环境变量 AI_API_KEY）。
     * 这样管理端改配置无需重启后端即可生效。
     */
    private String resolve(String key, String fallback) {
        try {
            SysConfig c = configMapper.selectByKey(key);
            if (c != null && c.getConfigValue() != null && !c.getConfigValue().isBlank()) {
                return c.getConfigValue();
            }
        } catch (Exception e) {
            log.warn("[AI Gateway] 读取 sys_config {} 失败，使用默认值: {}", key, e.getMessage());
        }
        return fallback;
    }
    private int resolveInt(String key, int fallback) {
        try { return Integer.parseInt(resolve(key, String.valueOf(fallback))); }
        catch (Exception e) { return fallback; }
    }
    private boolean resolveBool(String key, boolean fallback) {
        return Boolean.parseBoolean(resolve(key, String.valueOf(fallback)));
    }

    /**
     * 解析 AI 密钥，按优先级依次回退：
     *   1) sys_config 表的 ai.api-key（管理端「AI 对话配置」实时写入，改完立即生效）
     *   2) 环境变量 AI_API_KEY（systemd EnvironmentFile / docker env 注入）
     *   3) @Value 注入的 ai.api-key（application.yml 或 -D 参数）
     *
     * 【为什么必须有第 2 步】Spring Boot 的环境变量映射规则是「下划线→点号」，
     * 即 AI_API_KEY 会被映射成属性 ai.api.key，而配置项名是 ai.api-key —— 两者不等价，
     * 因此 @Value("${ai.api-key:}") 取不到环境变量 AI_API_KEY 的值。
     * 若不显式回退，会出现「管理端显示已配置、实际调用却在走降级话术」的假象。
     */
    private String resolveApiKey() {
        String key = resolve("ai.api-key", "");
        if (key == null || key.isBlank()) {
            String env = System.getenv("AI_API_KEY");
            if (env != null && !env.isBlank()) {
                key = env;
            } else {
                key = this.apiKey;
            }
        }
        return key == null ? "" : key;
    }

    @Override
    public String chat(String systemPrompt, List<Map<String, String>> history, String userMessage) {
        boolean enabled = resolveBool("ai.enabled", this.enabled);
        String apiKey = resolveApiKey();
        String baseUrl = resolve("ai.base-url", this.baseUrl);
        String model = resolve("ai.model", this.model);
        int maxToken = resolveInt("ai.max-token", this.maxToken);
        int timeoutSeconds = resolveInt("ai.timeout", this.timeout);

        if (!enabled || apiKey == null || apiKey.isBlank()) {
            log.info("[AI Gateway] AI未启用或未配置Key，返回降级话术");
            return getFallbackReply(userMessage);
        }

        try {
            String endpoint = baseUrl.endsWith("/") ? baseUrl + "chat/completions" : baseUrl + "/chat/completions";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            // 腾讯云 TokenHub 做了反盗链校验：必须带 console.cloud.tencent.com 来源头
            headers.set("Origin", "https://console.cloud.tencent.com");
            headers.set("Referer", "https://console.cloud.tencent.com/");
            headers.set("User-Agent", "Mozilla/5.0 (compatible; MentalHealthApp/1.0)");

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));

            if (history != null) {
                for (Map<String, String> msg : history) {
                    messages.add(Map.of("role", msg.get("role"), "content", msg.get("content")));
                }
            }
            messages.add(Map.of("role", "user", "content", userMessage));

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("max_tokens", maxToken);
            body.put("temperature", 0.7);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            log.info("[AI Gateway] 请求 model={}, endpoint={}, max_tokens={}, timeout={}s",
                model, endpoint, maxToken, timeoutSeconds);

            // 每次按运行时配置构建客户端，保证管理员调整“请求超时”后立即生效
            RestTemplate restTemplate = buildRestTemplate(timeoutSeconds);

            ResponseEntity<String> resp = restTemplate.exchange(
                endpoint, HttpMethod.POST, entity, String.class);

            if (resp.getStatusCode().is2xxSuccessful()) {
                JsonNode root = mapper.readTree(resp.getBody());
                JsonNode message = root.path("choices").path(0).path("message");
                String content = message.path("content").asText("");
                // 推理模型会把思维链放在 reasoning_content，正文为空时尝试从中兜底提取
                if (content == null || content.isBlank()) {
                    content = message.path("reasoning_content").asText("");
                    if (!content.isBlank()) {
                        log.warn("[AI Gateway] 模型未返回正文，已回退使用 reasoning_content");
                    }
                }
                if (content == null) {
                    content = "";
                }
                String finishReason = root.path("choices").path(0).path("finish_reason").asText("");
                log.info("[AI Gateway] AI回复成功，长度={}, finish_reason={}", content.length(), finishReason);
                return content;
            } else {
                log.error("[AI Gateway] AI请求失败 status={} body={}", resp.getStatusCode(), resp.getBody());
                return getFallbackReply(userMessage);
            }
        } catch (Exception e) {
            log.error("[AI Gateway] AI调用异常: {}", e.getMessage());
            return getFallbackReply(userMessage);
        }
    }

    /** 构建带连接/读取超时的 HTTP 客户端（超时秒数由管理端配置实时决定） */
    private RestTemplate buildRestTemplate(int timeoutSeconds) {
        int ms = Math.max(1, timeoutSeconds) * 1000;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Math.min(ms, 15000));   // 连接超时最多 15s
        factory.setReadTimeout(ms);                      // 读取超时 = 管理端配置的秒数
        RestTemplate rt = new RestTemplate(factory);
        rt.setErrorHandler(new ResponseErrorHandler() {
            @Override
            public boolean hasError(org.springframework.http.client.ClientHttpResponse response) {
                return false; // 交由业务分支处理错误状态码
            }
            @Override
            public void handleError(org.springframework.http.client.ClientHttpResponse response) {
                // no-op
            }
        });
        return rt;
    }

    private String getFallbackReply(String userMessage) {
        String lower = userMessage.toLowerCase();
        if (lower.contains("焦虑") || lower.contains("压力")) {
            return "我能理解你现在的感受。试着做几次深呼吸：吸气4秒，屏住呼吸4秒，呼气6秒，重复几次可以缓解紧张感。\n\n如果情绪持续低落，建议你预约心理咨询师，获得更专业的支持。";
        } else if (lower.contains("抑郁") || lower.contains("难过") || lower.contains("不开心")) {
            return "谢谢你愿意倾诉。\n\n当感到低落时，可以尝试：\n1. 记录三件今天发生的好事\n2. 出门走走，晒晒太阳\n3. 和信任的人聊聊\n\n如果持续感到困扰，请联系我们的小助手或心理咨询师。";
        } else if (lower.contains("睡不着") || lower.contains("失眠")) {
            return "睡眠对心理健康很重要。\n\n建议：\n1. 睡前30分钟避免使用手机\n2. 听一些轻音乐或白噪音\n3. 尝试478呼吸法帮助入睡\n\n如果长期失眠，建议咨询专业医生。";
        } else if (lower.contains("人际") || lower.contains("朋友") || lower.contains("孤独")) {
            return "人际关系的困扰很常见。\n\n建议：\n1. 主动联系一位老朋友\n2. 参加学校的社团活动\n3. 学会表达自己的感受\n\n你并不孤单，很多人都有类似的困惑。";
        } else if (lower.contains("学习") || lower.contains("考试") || lower.contains("成绩")) {
            return "学业压力是大学生常见的困扰。\n\n建议：\n1. 制定合理的学习计划\n2. 番茄工作法：专注25分钟，休息5分钟\n3. 遇到困难及时向老师或同学求助\n\n记住，尽力就好，不必过于苛求自己。";
        } else {
            return "谢谢你的分享。\n\n作为你的AI心理小助手，我能提供一些心理健康知识和放松技巧。\n\n如果你的困扰持续或加重，建议：\n1. 预约学校的心理咨询\n2. 使用系统中的自助工具放松一下\n3. 和身边信任的人聊聊\n\n我随时在这里陪伴你！";
        }
    }

    @Override
    public boolean isEnabled() {
        return resolveBool("ai.enabled", this.enabled) && !(resolveApiKey()).isBlank();
    }

    @Override
    public String getModel() { return resolve("ai.model", this.model); }

    @Override
    public int getDailyLimit() { return resolveInt("ai.daily-limit", this.dailyLimit); }

    @Override
    public int getMaxToken() { return resolveInt("ai.max-token", this.maxToken); }

    @Override
    public int getTimeout() { return resolveInt("ai.timeout", this.timeout); }

    @Override
    public String getBaseUrl() { return resolve("ai.base-url", this.baseUrl); }

    @Override
    public boolean isModelCallable() {
        String key = resolveApiKey();
        return resolveBool("ai.enabled", this.enabled) && key != null && !key.isBlank();
    }
}
