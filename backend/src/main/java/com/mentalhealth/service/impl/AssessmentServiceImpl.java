package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.AssessmentAnswerDTO;
import com.mentalhealth.dto.AssessmentSubmitDTO;
import com.mentalhealth.entity.AssessmentAnswer;
import com.mentalhealth.entity.AssessmentRecord;
import com.mentalhealth.entity.Scale;
import com.mentalhealth.mapper.AssessmentAnswerMapper;
import com.mentalhealth.mapper.AssessmentRecordMapper;
import com.mentalhealth.mapper.ScaleMapper;
import com.mentalhealth.service.AssessmentService;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.RecommendService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 测评服务实现：提交、风险分层（Level1-4）、历史与详情
 */
@Service
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRecordMapper recordMapper;
    private final AssessmentAnswerMapper answerMapper;
    private final ScaleMapper scaleMapper;
    private final RecommendService recommendService;
    private final LogService logService;

    public AssessmentServiceImpl(AssessmentRecordMapper recordMapper, AssessmentAnswerMapper answerMapper,
                                 ScaleMapper scaleMapper, RecommendService recommendService, LogService logService) {
        this.recordMapper = recordMapper;
        this.answerMapper = answerMapper;
        this.scaleMapper = scaleMapper;
        this.recommendService = recommendService;
        this.logService = logService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssessmentRecord submit(Long userId, AssessmentSubmitDTO dto) {
        Scale scale = scaleMapper.selectById(dto.getScaleId());
        if (scale == null) {
            throw new BusinessException("量表不存在");
        }
        List<AssessmentAnswerDTO> answers = dto.getAnswers();
        if (answers == null || answers.isEmpty()) {
            throw new BusinessException("请至少作答一题");
        }
        int totalScore = 0;
        for (AssessmentAnswerDTO a : answers) {
            totalScore += a.getScore() != null ? a.getScore() : 0;
        }
        // 得分率：按每题满分5分估算
        int maxTotal = scale.getQuestionCount() != null && scale.getQuestionCount() > 0
                ? scale.getQuestionCount() * 5 : answers.size() * 5;
        double rate = maxTotal > 0 ? (double) totalScore / maxTotal : 0;
        int riskLevel = levelByRate(rate);
        String resultText = resultText(riskLevel);

        AssessmentRecord record = new AssessmentRecord();
        record.setUserId(userId);
        record.setScaleId(scale.getId());
        record.setTotalScore(totalScore);
        record.setRiskLevel(riskLevel);
        record.setResultText(resultText);
        recordMapper.insert(record);

        List<AssessmentAnswer> answerList = new ArrayList<>();
        for (AssessmentAnswerDTO a : answers) {
            AssessmentAnswer answer = new AssessmentAnswer();
            answer.setRecordId(record.getId());
            answer.setQuestionId(a.getQuestionId());
            answer.setAnswer(a.getAnswer());
            answer.setScore(a.getScore());
            answerList.add(answer);
        }
        answerMapper.insertBatch(answerList);

        // 生成个性化推荐
        try {
            recommendService.generate(userId);
        } catch (Exception ignored) {
            // 推荐失败不影响测评主流程
        }
        logService.add(userId, "完成测评", "完成量表：" + scale.getName() + "，风险层级L" + riskLevel, null);
        return record;
    }

    /** 风险分层：得分率越低风险越低（Level1 低风险 ~ Level4 高风险） */
    private int levelByRate(double rate) {
        if (rate < 0.3) {
            return 1;
        } else if (rate < 0.6) {
            return 2;
        } else if (rate < 0.8) {
            return 3;
        }
        return 4;
    }

    private String resultText(int level) {
        switch (level) {
            case 1:
                return "低风险：目前状态良好，请保持规律作息与积极心态。";
            case 2:
                return "中低风险：偶有情绪波动属正常现象，建议关注自我调节，可浏览心理知识自助学习。";
            case 3:
                return "中高风险：近期可能存在较明显压力与情绪困扰，建议使用自助减压工具，并可预约心理服务人员进行沟通。";
            case 4:
                return "高风险：请务必重视当前状态，建议尽快预约心理服务人员或使用紧急求助功能，我们会尽快为您提供支持。";
            default:
                return "测评完成。";
        }
    }

    @Override
    public PageResult<AssessmentRecord> myRecords(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<AssessmentRecord> list = recordMapper.selectByUser(userId, offset, size);
        long total = recordMapper.countByUser(userId);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public Map<String, Object> recordDetail(Long id) {
        AssessmentRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("测评记录不存在");
        }
        List<AssessmentAnswer> answers = answerMapper.selectByRecordId(id);
        Scale scale = scaleMapper.selectById(record.getScaleId());
        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("answers", answers);
        result.put("scaleName", scale != null ? scale.getName() : "");
        return result;
    }

    @Override
    public AssessmentRecord latest(Long userId) {
        return recordMapper.selectLatestByUser(userId);
    }
}
