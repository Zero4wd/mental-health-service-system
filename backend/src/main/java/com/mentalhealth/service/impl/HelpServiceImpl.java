package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.HelpRequestDTO;
import com.mentalhealth.entity.HelpRequest;
import com.mentalhealth.mapper.HelpRequestMapper;
import com.mentalhealth.service.HelpService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 紧急求助服务实现：状态 0待处理 -> 1处理中 -> 2已处理
 */
@Service
public class HelpServiceImpl implements HelpService {

    private final HelpRequestMapper helpRequestMapper;
    private final LogService logService;

    public HelpServiceImpl(HelpRequestMapper helpRequestMapper, LogService logService) {
        this.helpRequestMapper = helpRequestMapper;
        this.logService = logService;
    }

    @Override
    public void submit(Long userId, HelpRequestDTO dto) {
        HelpRequest request = new HelpRequest();
        request.setUserId(userId);
        request.setType(dto.getType() != null ? dto.getType() : 1);
        request.setContent(dto.getContent());
        request.setContact(dto.getContact());
        request.setStatus(0);
        helpRequestMapper.insert(request);
        logService.add(userId, "提交求助", request.getType() == 2 ? "提交意见反馈" : "提交紧急求助", null);
    }

    @Override
    public List<HelpRequest> myRequests(Long userId) {
        return helpRequestMapper.selectByUser(userId);
    }

    @Override
    public PageResult<HelpRequest> listAll(Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<HelpRequest> list = helpRequestMapper.selectAll(status, offset, size);
        long total = helpRequestMapper.countAll(status);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void process(Long handlerId, Long id, Integer status) {
        HelpRequest request = helpRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("求助记录不存在");
        }
        if (status != 1 && status != 2) {
            throw new BusinessException("非法状态");
        }
        helpRequestMapper.updateStatus(id, status, handlerId);
        logService.add(handlerId, "处理求助", "求助ID=" + id + " 状态=" + status, null);
    }
}
