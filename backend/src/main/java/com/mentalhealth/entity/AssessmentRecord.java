package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class AssessmentRecord extends BaseEntity {

            private Long userId;
      private Long scaleId;
      private Integer totalScore;
      private Integer riskLevel;
      private String resultText;
      private LocalDateTime createTime;

                  public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Long getScaleId() { return scaleId; }
      public void setScaleId(Long scaleId) { this.scaleId = scaleId; }
      public Integer getTotalScore() { return totalScore; }
      public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
      public Integer getRiskLevel() { return riskLevel; }
      public void setRiskLevel(Integer riskLevel) { this.riskLevel = riskLevel; }
      public String getResultText() { return resultText; }
      public void setResultText(String resultText) { this.resultText = resultText; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public AssessmentRecord() {}
}
