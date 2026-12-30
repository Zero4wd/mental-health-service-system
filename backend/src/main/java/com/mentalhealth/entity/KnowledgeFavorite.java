package com.mentalhealth.entity;

import java.time.LocalDateTime;

/**
 * 科普文章收藏实体
 */
public class KnowledgeFavorite extends BaseEntity {

    private Long userId;
    private Long knowledgeId;
    private LocalDateTime createTime;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getKnowledgeId() { return knowledgeId; }
    public void setKnowledgeId(Long knowledgeId) { this.knowledgeId = knowledgeId; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public KnowledgeFavorite() {}
}
