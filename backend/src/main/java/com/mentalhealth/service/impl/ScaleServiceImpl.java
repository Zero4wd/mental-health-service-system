package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.entity.Scale;
import com.mentalhealth.entity.ScaleQuestion;
import com.mentalhealth.mapper.ScaleMapper;
import com.mentalhealth.mapper.ScaleQuestionMapper;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.ScaleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 测评量表服务实现
 */
@Service
public class ScaleServiceImpl implements ScaleService {

    private final ScaleMapper scaleMapper;
    private final ScaleQuestionMapper scaleQuestionMapper;
    private final LogService logService;

    public ScaleServiceImpl(ScaleMapper scaleMapper, ScaleQuestionMapper scaleQuestionMapper, LogService logService) {
        this.scaleMapper = scaleMapper;
        this.scaleQuestionMapper = scaleQuestionMapper;
        this.logService = logService;
    }

    @Override
    public List<Scale> list(Integer type, Integer status) {
        return scaleMapper.selectList(type, status);
    }

    @Override
    public Scale detail(Long id) {
        return scaleMapper.selectById(id);
    }

    @Override
    public Map<String, Object> detailWithQuestions(Long id) {
        Scale scale = scaleMapper.selectById(id);
        if (scale == null) {
            throw new BusinessException("量表不存在");
        }
        List<ScaleQuestion> questions = scaleQuestionMapper.selectByScaleId(id);
        Map<String, Object> result = new HashMap<>();
        result.put("scale", scale);
        result.put("questions", questions);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(Scale scale, List<ScaleQuestion> questions) {
        if (scale.getQuestionCount() == null && questions != null) {
            scale.setQuestionCount(questions.size());
        }
        if (scale.getStatus() == null) {
            scale.setStatus(1);
        }
        scaleMapper.insert(scale);
        if (questions != null && !questions.isEmpty()) {
            for (int i = 0; i < questions.size(); i++) {
                ScaleQuestion q = questions.get(i);
                q.setScaleId(scale.getId());
                q.setQuestionNo(i + 1);
                q.setSort(i + 1);
            }
            scaleQuestionMapper.insertBatch(questions);
        }
        logService.add(null, "新增量表", "新增量表：" + scale.getName(), null);
    }

    @Override
    public void update(Scale scale) {
        scaleMapper.update(scale);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        scaleQuestionMapper.deleteByScaleId(id);
        scaleMapper.deleteById(id);
        logService.add(null, "删除量表", "删除量表ID=" + id, null);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        scaleMapper.updateStatus(id, status);
    }
}
