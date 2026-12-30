package com.mentalhealth.dto;
import java.util.List;


public class AssessmentSubmitDTO {

    private Long scaleId;
    private List<AssessmentAnswerDTO> answers;

    public Long getScaleId() { return scaleId; }
    public void setScaleId(Long scaleId) { this.scaleId = scaleId; }
    public List<AssessmentAnswerDTO> getAnswers() { return answers; }
    public void setAnswers(List<AssessmentAnswerDTO> answers) { this.answers = answers; }

    public AssessmentSubmitDTO() {}
}
