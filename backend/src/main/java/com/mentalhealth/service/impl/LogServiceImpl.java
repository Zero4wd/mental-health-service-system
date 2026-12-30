package com.mentalhealth.service.impl;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.entity.SystemLog;
import com.mentalhealth.mapper.SystemLogMapper;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统日志服务实现
 */
@Service
public class LogServiceImpl implements LogService {

    private final SystemLogMapper logMapper;

    public LogServiceImpl(SystemLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    @Override
    public void add(Long userId, String action, String detail, String ip) {
        SystemLog log = new SystemLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setDetail(detail);
        log.setIp(ip);
        log.setCreateTime(LocalDateTime.now());
        logMapper.insert(log);
    }

    @Override
    public PageResult<SystemLog> list(String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<SystemLog> list = logMapper.selectAll(keyword, offset, size);
        long total = logMapper.countAll(keyword);
        return new PageResult<>(list, total, page, size);
    }
}
