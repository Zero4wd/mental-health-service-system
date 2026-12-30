package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.FollowUpDTO;
import com.mentalhealth.entity.FollowUp;
import com.mentalhealth.mapper.FollowUpMapper;
import com.mentalhealth.service.FollowUpService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 回访服务实现
 */
@Service
public class FollowUpServiceImpl implements FollowUpService {

    private final FollowUpMapper followUpMapper;
    private final LogService logService;

    public FollowUpServiceImpl(FollowUpMapper followUpMapper, LogService logService) {
        this.followUpMapper = followUpMapper;
        this.logService = logService;
    }

    @Override
    public FollowUp create(Long counselorId, FollowUpDTO dto) {
        FollowUp followUp = new FollowUp();
        followUp.setCounselorId(counselorId);
        followUp.setConsultationId(dto.getConsultationId());
        followUp.setFollowUpTime(LocalDateTime.parse(dto.getFollowUpTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        followUp.setContent(dto.getContent());
        followUp.setStatus(0);
        followUpMapper.insert(followUp);
        logService.add(counselorId, "创建回访", "咨询ID=" + dto.getConsultationId(), null);
        return followUp;
    }

    @Override
    public PageResult<FollowUp> list(Long counselorId, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<FollowUp> list = followUpMapper.selectByCounselor(counselorId, status, offset, size);
        long total = followUpMapper.countByCounselor(counselorId, status);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        FollowUp followUp = followUpMapper.selectById(id);
        if (followUp == null) {
            throw new BusinessException("回访记录不存在");
        }
        followUpMapper.updateStatus(id, status);
    }

    @Override
    public List<FollowUp> reminders(Long counselorId) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return followUpMapper.selectReminders(counselorId, now.plusDays(1).format(fmt), now.minusDays(2).format(fmt));
    }

    @Override
    public FollowUp remind(Long counselorId, Long followUpId) {
        FollowUp followUp = followUpMapper.selectById(followUpId);
        if (followUp == null || !followUp.getCounselorId().equals(counselorId)) {
            throw new BusinessException("回访记录不存在");
        }
        logService.add(counselorId, "回访提醒", "手动触发回访提醒，回访ID=" + followUpId, null);
        return followUp;
    }
}
