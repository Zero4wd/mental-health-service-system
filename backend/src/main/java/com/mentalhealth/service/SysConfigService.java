package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 系统配置服务
 */
public interface SysConfigService {

    List<SysConfig> list();

    void set(SysConfig config);

    void delete(String configKey);

    /** 服务配置（service.* 键）与变更日志 */
    Map<String, Object> serviceConfig();

    /** 批量保存服务配置 */
    void saveServiceConfig(Map<String, String> configs);

    /** AI 对话配置（读取 ai.* 并返回，apiKey 脱敏） */
    Map<String, Object> getAiConfig();

    /** 保存 AI 对话配置（apiKey 为空则保留原值） */
    void saveAiConfig(Map<String, String> configs);
}
