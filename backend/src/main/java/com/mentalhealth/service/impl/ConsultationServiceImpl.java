package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.ConsultationSaveDTO;
import com.mentalhealth.dto.MessageDTO;
import com.mentalhealth.entity.Appointment;
import com.mentalhealth.entity.ConsultationMessage;
import com.mentalhealth.entity.ConsultationRecord;
import com.mentalhealth.mapper.AppointmentMapper;
import com.mentalhealth.mapper.ConsultationMessageMapper;
import com.mentalhealth.mapper.ConsultationRecordMapper;
import com.mentalhealth.service.ConsultationService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 咨询记录与留言服务实现
 */
@Service
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRecordMapper recordMapper;
    private final ConsultationMessageMapper messageMapper;
    private final AppointmentMapper appointmentMapper;
    private final LogService logService;

    public ConsultationServiceImpl(ConsultationRecordMapper recordMapper, ConsultationMessageMapper messageMapper,
                                   AppointmentMapper appointmentMapper, LogService logService) {
        this.recordMapper = recordMapper;
        this.messageMapper = messageMapper;
        this.appointmentMapper = appointmentMapper;
        this.logService = logService;
    }

    @Override
    public ConsultationRecord saveRecord(Long counselorId, ConsultationSaveDTO dto) {
        Appointment appointment = appointmentMapper.selectById(dto.getAppointmentId());
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (!appointment.getCounselorId().equals(counselorId)) {
            throw new BusinessException("无权操作该预约");
        }
        ConsultationRecord record = new ConsultationRecord();
        record.setUserId(appointment.getUserId());
        record.setCounselorId(counselorId);
        record.setAppointmentId(appointment.getId());
        record.setServiceProcess(dto.getServiceProcess());
        record.setSummary(dto.getSummary());
        record.setCreateTime(LocalDateTime.now());
        recordMapper.insert(record);
        // 预约完成
        if (appointment.getStatus() == 1) {
            appointmentMapper.updateStatus(appointment.getId(), 2, null);
        }
        logService.add(counselorId, "填写咨询记录", "预约ID=" + appointment.getId(), null);
        return record;
    }

    @Override
    public PageResult<ConsultationRecord> myRecords(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<ConsultationRecord> list = recordMapper.selectByUser(userId, offset, size);
        long total = recordMapper.countByUser(userId);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public PageResult<ConsultationRecord> counselorRecords(Long counselorId, int page, int size) {
        int offset = (page - 1) * size;
        List<ConsultationRecord> list = recordMapper.selectByCounselor(counselorId, offset, size);
        long total = recordMapper.countByCounselor(counselorId);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public Map<String, Object> recordDetail(Long id) {
        ConsultationRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("咨询记录不存在");
        }
        List<ConsultationMessage> messages = messageMapper.selectByConsultationId(id);
        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("messages", messages);
        return result;
    }

    @Override
    public ConsultationMessage sendMessage(Long userId, MessageDTO dto) {
        ConsultationRecord record = recordMapper.selectById(dto.getConsultationId());
        if (record == null) {
            throw new BusinessException("咨询记录不存在");
        }
        if (!record.getUserId().equals(userId) && !record.getCounselorId().equals(userId)) {
            throw new BusinessException("无权在此咨询中留言");
        }
        ConsultationMessage message = new ConsultationMessage();
        message.setConsultationId(dto.getConsultationId());
        message.setContent(dto.getContent());
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        if (record.getUserId().equals(userId)) {
            message.setUserId(userId);
            message.setMsgType(1);
        } else {
            message.setCounselorId(userId);
            message.setMsgType(2);
        }
        messageMapper.insert(message);
        return message;
    }

    @Override
    public List<ConsultationMessage> userMessages(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        return messageMapper.selectByUser(userId, offset, size);
    }

    @Override
    public List<ConsultationMessage> getMessages(Long consultationId, Long userId, String role) {
        ConsultationRecord record = recordMapper.selectById(consultationId);
        if (record == null) {
            throw new BusinessException("咨询记录不存在");
        }
        boolean student = record.getUserId().equals(userId);
        boolean counselor = "COUNSELOR".equals(role) && record.getCounselorId().equals(userId);
        if (!student && !counselor) {
            throw new BusinessException("无权查看该咨询留言");
        }
        return messageMapper.selectByConsultationId(consultationId);
    }

    @Override
    public void markRead(Long consultationId, Long userId, String role) {
        List<ConsultationMessage> messages = messageMapper.selectByConsultationId(consultationId);
        for (ConsultationMessage m : messages) {
            Long senderId = m.getUserId() != null ? m.getUserId() : m.getCounselorId();
            if (m.getIsRead() != null && m.getIsRead() == 0 && !senderId.equals(userId)) {
                messageMapper.updateRead(m.getId());
            }
        }
    }
}
