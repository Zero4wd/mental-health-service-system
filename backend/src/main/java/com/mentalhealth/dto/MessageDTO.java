package com.mentalhealth.dto;


public class MessageDTO {

    private Long consultationId;
    private String content;

    public Long getConsultationId() { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public MessageDTO() {}
}
