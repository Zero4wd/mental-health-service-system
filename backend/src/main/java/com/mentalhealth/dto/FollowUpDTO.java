package com.mentalhealth.dto;


public class FollowUpDTO {

    private Long consultationId;
    private String followUpTime;
    private String content;

    public Long getConsultationId() { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }
    public String getFollowUpTime() { return followUpTime; }
    public void setFollowUpTime(String followUpTime) { this.followUpTime = followUpTime; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public FollowUpDTO() {}
}
