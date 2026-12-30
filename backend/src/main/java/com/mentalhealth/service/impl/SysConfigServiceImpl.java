package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.entity.SysConfig;
import com.mentalhealth.entity.SystemLog;
import com.mentalhealth.mapper.SysConfigMapper;
import com.mentalhealth.mapper.SystemLogMapper;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.SysConfigService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置服务实现
 */
@Service
public class SysConfigServiceImpl implements SysConfigService {

    private final SysConfigMapper configMapper;
    private final SystemLogMapper systemLogMapper;
    private final LogService logService;

    public SysConfigServiceImpl(SysConfigMapper configMapper, SystemLogMapper systemLogMapper, LogService logService) {
        this.configMapper = configMapper;
        this.systemLogMapper = systemLogMapper;
        this.logService = logService;
    }

    @Override
    public List<SysConfig> list() {
        // 敏感密钥不通过通用配置列表返回，统一由 /admin/ai-config 脱敏接口管理
        List<SysConfig> result = new ArrayList<>();
        for (SysConfig c : configMapper.selectAll()) {
            if (!"ai.api-key".equals(c.getConfigKey())) {
                result.add(c);
            }
        }
        return result;
    }

    @Override
    public void set(SysConfig config) {
        if ("ai.api-key".equals(config.getConfigKey())) {
            throw new BusinessException("API Key 请通过「AI 对话配置」功能维护");
        }
        SysConfig exist = configMapper.selectByKey(config.getConfigKey());
        if (exist != null) {
            exist.setConfigValue(config.getConfigValue());
            exist.setDescription(config.getDescription());
            configMapper.updateByKey(exist);
        } else {
            configMapper.insert(config);
        }
    }

    @Override
    public void delete(String configKey) {
        configMapper.deleteByKey(configKey);
    }

    @Override
    public Map<String, Object> serviceConfig() {
        List<Map<String, String>> configs = new ArrayList<>();
        for (SysConfig c : configMapper.selectAll()) {
            if (c.getConfigKey() != null && c.getConfigKey().startsWith("service.")) {
                Map<String, String> item = new HashMap<>();
                item.put("configKey", c.getConfigKey());
                item.put("configValue", c.getConfigValue());
                item.put("description", c.getDescription());
                configs.add(item);
            }
        }
        List<SystemLog> logs = systemLogMapper.selectAll("服务配置", 0, 50);
        Map<String, Object> result = new HashMap<>();
        result.put("configs", configs);
        result.put("logs", logs);
        return result;
    }

    @Override
    public void saveServiceConfig(Map<String, String> configs) {
        if (configs == null) {
            return;
        }
        for (Map.Entry<String, String> e : configs.entrySet()) {
            SysConfig config = new SysConfig();
            config.setConfigKey(e.getKey());
            config.setConfigValue(e.getValue());
            config.setDescription("服务配置");
            set(config);
        }
        logService.add(null, "服务配置", "管理员更新服务配置，共" + configs.size() + "项", null);
    }

    @Override
    public Map<String, Object> getAiConfig() {
        Map<String, Object> m = new HashMap<>();
        m.put("enabled", resolve("ai.enabled", "true"));
        m.put("model", resolve("ai.model", "deepseek/deepseek-flash"));
        m.put("baseUrl", resolve("ai.base-url", "https://tokenhub.tencentmaas.com/v1"));
        m.put("dailyLimit", resolve("ai.daily-limit", "1000000"));
        m.put("maxToken", resolve("ai.max-token", "4096"));
        m.put("timeout", resolve("ai.timeout", "60"));
        String key = resolve("ai.api-key", "");
        if (key == null || key.isBlank()) {
            key = System.getenv("AI_API_KEY"); // 回退到启动环境变量，避免管理端误以为未配置
        }
        m.put("apiKeyMasked", maskKey(key));
        return m;
    }

    @Override
    public void saveAiConfig(Map<String, String> configs) {
        if (configs == null) {
            return;
        }
        setIfPresent(configs, "ai.enabled", "AI对话启用开关");
        setIfPresent(configs, "ai.model", "AI对话模型(腾讯云TokenHub服务ID)");
        setIfPresent(configs, "ai.base-url", "AI对话API地址(OpenAI兼容)");
        setIfPresent(configs, "ai.daily-limit", "AI每日对话上限");
        setIfPresent(configs, "ai.max-token", "AI单次回复最大token");
        setIfPresent(configs, "ai.timeout", "AI请求超时秒数");
        // api-key：仅当非空才更新，空字符串表示“保留原值”
        String key = configs.get("ai.api-key");
        if (key != null && !key.isBlank()) {
            SysConfig c = new SysConfig();
            c.setConfigKey("ai.api-key");
            c.setConfigValue(key);
            c.setDescription("AI对话API密钥");
            set(c);
        }
        logService.add(null, "AI配置", "管理员更新AI对话配置", null);
    }

    private void setIfPresent(Map<String, String> cfg, String key, String desc) {
        String v = cfg.get(key);
        if (v != null) {
            SysConfig c = new SysConfig();
            c.setConfigKey(key);
            c.setConfigValue(v);
            c.setDescription(desc);
            set(c);
        }
    }

    private String resolve(String key, String def) {
        try {
            SysConfig c = configMapper.selectByKey(key);
            if (c != null && c.getConfigValue() != null && !c.getConfigValue().isBlank()) {
                return c.getConfigValue();
            }
        } catch (Exception e) {
            // 忽略，使用默认值
        }
        return def;
    }

    private String maskKey(String key) {
        if (key == null || key.isBlank()) {
            return "";
        }
        if (key.length() <= 8) {
            return "****";
        }
        return key.substring(0, 6) + "..." + key.substring(key.length() - 4);
    }
}
