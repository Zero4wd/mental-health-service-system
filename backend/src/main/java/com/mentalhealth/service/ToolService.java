package com.mentalhealth.service;

import com.mentalhealth.entity.SelfHelpTool;
import com.mentalhealth.entity.ToolUseRecord;
import java.util.List;

/**
 * 自助工具服务
 */
public interface ToolService {

    List<SelfHelpTool> list(Integer type);

    SelfHelpTool detail(Long id);

    void create(SelfHelpTool tool);

    void update(SelfHelpTool tool);

    void delete(Long id);

    /** 记录工具使用（学生使用放松工具时调用） */
    void recordUse(Long userId, Long toolId, Integer duration);

    /** 查询用户工具使用记录（用于档案聚合） */
    List<ToolUseRecord> userToolRecords(Long userId, int page, int size);
}
