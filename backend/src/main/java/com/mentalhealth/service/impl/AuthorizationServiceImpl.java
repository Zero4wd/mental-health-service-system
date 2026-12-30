package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.dto.DataAuthorizationDTO;
import com.mentalhealth.entity.AssessmentRecord;
import com.mentalhealth.entity.DataAuthorization;
import com.mentalhealth.entity.MoodCheckin;
import com.mentalhealth.mapper.AssessmentRecordMapper;
import com.mentalhealth.mapper.DataAuthorizationMapper;
import com.mentalhealth.mapper.MoodCheckinMapper;
import com.mentalhealth.service.AuthorizationService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据授权服务实现：authorized=1 才可见
 * dataType: 1=测评数据 2=心情数据 3=全部
 */
@Service
public class AuthorizationServiceImpl implements AuthorizationService {

    private final DataAuthorizationMapper authorizationMapper;
    private final AssessmentRecordMapper assessmentRecordMapper;
    private final MoodCheckinMapper moodCheckinMapper;
    private final LogService logService;

    public AuthorizationServiceImpl(DataAuthorizationMapper authorizationMapper,
                                    AssessmentRecordMapper assessmentRecordMapper,
                                    MoodCheckinMapper moodCheckinMapper, LogService logService) {
        this.authorizationMapper = authorizationMapper;
        this.assessmentRecordMapper = assessmentRecordMapper;
        this.moodCheckinMapper = moodCheckinMapper;
        this.logService = logService;
    }

    @Override
    public void setAuthorization(Long userId, DataAuthorizationDTO dto) {
        DataAuthorization auth = authorizationMapper.selectByUserAndCounselor(userId, dto.getCounselorId(), dto.getDataType());
        if (auth == null) {
            auth = new DataAuthorization();
            auth.setUserId(userId);
            auth.setCounselorId(dto.getCounselorId());
            auth.setDataType(dto.getDataType());
        }
        auth.setAuthorized(dto.getAuthorized() != null ? dto.getAuthorized() : 1);
        authorizationMapper.upsert(auth);
        logService.add(userId, "数据授权", "对心理服务人员ID=" + dto.getCounselorId()
                + " 数据类型=" + dto.getDataType() + " 授权=" + dto.getAuthorized(), null);
    }

    @Override
    public List<DataAuthorization> myAuthorizations(Long userId) {
        return authorizationMapper.selectByUser(userId);
    }

    @Override
    public List<Long> authorizedUserIds(Long counselorId) {
        List<DataAuthorization> list = authorizationMapper.selectByCounselor(counselorId);
        List<Long> ids = new ArrayList<>();
        for (DataAuthorization a : list) {
            if (a.getAuthorized() != null && a.getAuthorized() == 1 && !ids.contains(a.getUserId())) {
                ids.add(a.getUserId());
            }
        }
        return ids;
    }

    @Override
    public List<Integer> authorizedTypes(Long userId, Long counselorId) {
        List<DataAuthorization> list = authorizationMapper.selectByUser(userId);
        List<Integer> types = new ArrayList<>();
        for (DataAuthorization a : list) {
            if (a.getAuthorized() != null && a.getAuthorized() == 1
                    && a.getCounselorId() != null && a.getCounselorId().equals(counselorId)) {
                types.add(a.getDataType());
            }
        }
        return types;
    }

    @Override
    public Map<String, Object> studentData(Long counselorId, Long studentId) {
        List<Integer> types = authorizedTypes(studentId, counselorId);
        boolean authAll = types.contains(3);
        boolean authAssessment = authAll || types.contains(1);
        boolean authMood = authAll || types.contains(2);

        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> assessments = new ArrayList<>();
        if (authAssessment) {
            List<AssessmentRecord> records = assessmentRecordMapper.selectByUser(studentId, 0, 50);
            for (AssessmentRecord r : records) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", r.getId());
                m.put("scaleId", r.getScaleId());
                m.put("totalScore", r.getTotalScore());
                m.put("riskLevel", r.getRiskLevel());
                m.put("resultText", r.getResultText());
                m.put("createTime", r.getCreateTime());
                assessments.add(m);
            }
        }
        List<MoodCheckin> moods = authMood ? moodCheckinMapper.selectHistory(studentId, 0, 90) : new ArrayList<>();
        result.put("authorizedTypes", types);
        result.put("assessments", assessments);
        result.put("moods", moods);
        return result;
    }
}
