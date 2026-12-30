package com.mentalhealth.entity;

import java.time.LocalDateTime;

/**
 * 科普文章浏览行为实体
 * 用于采集学生的浏览行为，作为个性化推荐中偏好匹配信号 P 的输入
 */
public class KnowledgeView extends BaseEntity {

    private Long userId;
    private Long knowledgeId;
    private LocalDateTime viewTime;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getKnowledgeId() { return knowledgeId; }
    public void setKnowledgeId(Long knowledgeId) { this.knowledgeId = knowledgeId; }
    public LocalDateTime getViewTime() { return viewTime; }
    public void setViewTime(LocalDateTime viewTime) { this.viewTime = viewTime; }

    public KnowledgeView() {}
}
