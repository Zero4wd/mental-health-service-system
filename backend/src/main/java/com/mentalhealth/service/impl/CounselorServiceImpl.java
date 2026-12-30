package com.mentalhealth.service.impl;

import com.mentalhealth.entity.Appointment;
import com.mentalhealth.entity.FollowUp;
import com.mentalhealth.mapper.AppointmentMapper;
import com.mentalhealth.mapper.AssessmentRecordMapper;
import com.mentalhealth.mapper.ConsultationRecordMapper;
import com.mentalhealth.mapper.FocusStudentMapper;
import com.mentalhealth.mapper.FollowUpMapper;
import com.mentalhealth.mapper.HelpRequestMapper;
import com.mentalhealth.service.CounselorService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 心理服务人员端服务实现
 */
@Service
public class CounselorServiceImpl implements CounselorService {

    private final AppointmentMapper appointmentMapper;
    private final FollowUpMapper followUpMapper;
    private final HelpRequestMapper helpRequestMapper;
    private final ConsultationRecordMapper consultationRecordMapper;
    private final AssessmentRecordMapper assessmentRecordMapper;
    private final FocusStudentMapper focusStudentMapper;
    private final LogService logService;

    public CounselorServiceImpl(AppointmentMapper appointmentMapper, FollowUpMapper followUpMapper,
                                HelpRequestMapper helpRequestMapper, ConsultationRecordMapper consultationRecordMapper,
                                AssessmentRecordMapper assessmentRecordMapper, FocusStudentMapper focusStudentMapper,
                                LogService logService) {
        this.appointmentMapper = appointmentMapper;
        this.followUpMapper = followUpMapper;
        this.helpRequestMapper = helpRequestMapper;
        this.consultationRecordMapper = consultationRecordMapper;
        this.assessmentRecordMapper = assessmentRecordMapper;
        this.focusStudentMapper = focusStudentMapper;
        this.logService = logService;
    }

    @Override
    public Map<String, Object> dashboard(Long counselorId) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String start = now.toLocalDate().atStartOfDay().format(fmt);
        String end = now.toLocalDate().plusDays(1).atStartOfDay().format(fmt);
        List<Appointment> todayAppointments = appointmentMapper.selectTodayByCounselor(counselorId, start, end);
        long pendingConfirm = appointmentMapper.countByCounselor(counselorId, 0);
        List<FollowUp> followUpReminders = followUpMapper.selectReminders(counselorId,
                now.plusDays(1).format(fmt), now.minusDays(2).format(fmt));
        long pendingHelp = helpRequestMapper.countAll(0);

        Map<String, Object> result = new HashMap<>();
        result.put("todayAppointments", todayAppointments);
        result.put("todayAppointmentCount", todayAppointments.size());
        result.put("pendingConfirmCount", pendingConfirm);
        result.put("followUpReminderCount", followUpReminders.size());
        result.put("followUpReminders", followUpReminders);
        result.put("pendingHelpCount", pendingHelp);
        return result;
    }

    @Override
    public List<Map<String, Object>> focusStudents(Long counselorId) {
        // 来源一：风险分级自动生成（riskLevel >= 3）
        List<Map<String, Object>> auto = assessmentRecordMapper.selectRiskStudents(3);
        for (Map<String, Object> row : auto) {
            row.put("focusSource", 2);
            row.put("focusReason", "测评风险分层达到 3 级及以上，系统自动纳入重点关注");
        }
        // 来源二：咨询师手动标记（去重后追加）
        List<Map<String, Object>> manual = counselorId != null ? focusStudentMapper.selectManualFocus(counselorId) : new java.util.ArrayList<>();
        java.util.Set<Object> exist = new java.util.HashSet<>();
        for (Map<String, Object> row : auto) {
            exist.add(row.get("userId"));
        }
        for (Map<String, Object> row : manual) {
            if (!exist.contains(row.get("userId"))) {
                auto.add(row);
            }
        }
        return auto;
    }

    @Override
    public void markFocus(Long counselorId, Long studentId, String reason) {
        focusStudentMapper.mark(studentId, counselorId, reason);
        logService.add(counselorId, "标记重点关注", "手动标记学生 #" + studentId + " 为重点关注：" + (reason == null ? "" : reason), null);
    }

    @Override
    public void unmarkFocus(Long counselorId, Long studentId) {
        focusStudentMapper.unmark(studentId, counselorId);
        logService.add(counselorId, "移出重点关注", "手动移出学生 #" + studentId, null);
    }

    @Override
    public List<Map<String, Object>> focusCandidates(Long counselorId) {
        return counselorId != null ? focusStudentMapper.selectCandidateStudents(counselorId) : new java.util.ArrayList<>();
    }

    @Override
    public Map<String, Object> stats(Long counselorId) {
        Map<String, Object> result = new HashMap<>();
        result.put("appointmentCount", appointmentMapper.countByCounselor(counselorId, null));
        result.put("consultationCount", consultationRecordMapper.countByCounselor(counselorId));
        result.put("followUpCount", followUpMapper.countByCounselor(counselorId, null));
        result.put("studentCount", appointmentMapper.countDistinctStudentsByCounselor(counselorId));
        return result;
    }
}
