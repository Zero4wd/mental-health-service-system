package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.entity.SelfHelpTool;
import com.mentalhealth.entity.ToolUseRecord;
import com.mentalhealth.mapper.SelfHelpToolMapper;
import com.mentalhealth.mapper.ToolUseRecordMapper;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.ToolService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 自助工具服务实现
 */
@Service
public class ToolServiceImpl implements ToolService {

    private final SelfHelpToolMapper toolMapper;
    private final ToolUseRecordMapper toolUseRecordMapper;
    private final LogService logService;

    public ToolServiceImpl(SelfHelpToolMapper toolMapper, ToolUseRecordMapper toolUseRecordMapper, LogService logService) {
        this.toolMapper = toolMapper;
        this.toolUseRecordMapper = toolUseRecordMapper;
        this.logService = logService;
    }

    @Override
    public List<SelfHelpTool> list(Integer type) {
        return toolMapper.selectList(type);
    }

    @Override
    public SelfHelpTool detail(Long id) {
        SelfHelpTool tool = toolMapper.selectById(id);
        if (tool == null) {
            throw new BusinessException("工具不存在");
        }
        return tool;
    }

    @Override
    public void create(SelfHelpTool tool) {
        if (tool.getStatus() == null) {
            tool.setStatus(1);
        }
        toolMapper.insert(tool);
        logService.add(null, "新增工具", "新增自助工具：" + tool.getName(), null);
    }

    @Override
    public void update(SelfHelpTool tool) {
        toolMapper.update(tool);
    }

    @Override
    public void delete(Long id) {
        toolMapper.deleteById(id);
        logService.add(null, "删除工具", "删除工具ID=" + id, null);
    }

    @Override
    public void recordUse(Long userId, Long toolId, Integer duration) {
        SelfHelpTool tool = toolMapper.selectById(toolId);
        if (tool == null) {
            throw new BusinessException("工具不存在");
        }
        ToolUseRecord record = new ToolUseRecord();
        record.setUserId(userId);
        record.setToolId(toolId);
        record.setToolName(tool.getName());
        record.setDuration(duration != null ? duration : 0);
        record.setCreateTime(LocalDateTime.now());
        toolUseRecordMapper.insert(record);
    }

    @Override
    public List<ToolUseRecord> userToolRecords(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        return toolUseRecordMapper.selectByUser(userId, offset, size);
    }
}
