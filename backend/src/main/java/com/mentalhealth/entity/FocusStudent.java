package com.mentalhealth.entity;

import java.time.LocalDateTime;

/**
 * 重点关注学生实体
 * source=1 人工标记（咨询师手动添加）；source=2 风险分级自动（由四级风险分级生成，不落库）
 */
public class FocusStudent extends BaseEntity {

    private Long studentId;
    private Long counselorId;
    private String reason;
    private Integer source;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCounselorId() { return counselorId; }
    public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Integer getSource() { return source; }
    public void setSource(Integer source) { this.source = source; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public FocusStudent() {}
}
