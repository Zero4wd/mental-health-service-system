package com.mentalhealth.entity;

import java.time.LocalDateTime;

public class AiPlanItem {
    private Long id;
    private Long planId;
    private Integer dayNum;
    private String phase;
    private String action;
    private Long recommendKnowledgeId;
    private Long recommendToolId;
    private Integer isCompleted;
    private LocalDateTime completedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Integer getDayNum() { return dayNum; }
    public void setDayNum(Integer dayNum) { this.dayNum = dayNum; }
    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public Long getRecommendKnowledgeId() { return recommendKnowledgeId; }
    public void setRecommendKnowledgeId(Long recommendKnowledgeId) { this.recommendKnowledgeId = recommendKnowledgeId; }
    public Long getRecommendToolId() { return recommendToolId; }
    public void setRecommendToolId(Long recommendToolId) { this.recommendToolId = recommendToolId; }
    public Integer getIsCompleted() { return isCompleted; }
    public void setIsCompleted(Integer isCompleted) { this.isCompleted = isCompleted; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public AiPlanItem() {}
}
