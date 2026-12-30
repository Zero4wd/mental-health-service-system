package com.mentalhealth.dto;


public class AssessmentAnswerDTO {

    private Long questionId;
    private String answer;
    private Integer score;

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public AssessmentAnswerDTO() {}
}
