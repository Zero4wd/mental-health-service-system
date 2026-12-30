package com.mentalhealth.dto;

import com.mentalhealth.entity.Scale;
import com.mentalhealth.entity.ScaleQuestion;

import java.util.List;

/**
 * 管理员新建量表请求：量表基本信息 + 题目列表
 */
public class ScaleCreateDTO {

    private Scale scale;

    private List<ScaleQuestion> questions;

    public Scale getScale() {
        return scale;
    }

    public void setScale(Scale scale) {
        this.scale = scale;
    }

    public List<ScaleQuestion> getQuestions() {
        return questions;
    }

    public void setQuestions(List<ScaleQuestion> questions) {
        this.questions = questions;
    }
}
