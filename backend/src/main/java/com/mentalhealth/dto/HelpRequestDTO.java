package com.mentalhealth.dto;


public class HelpRequestDTO {

    /** 类型：1紧急求助 2意见反馈（缺省按求助处理） */
    private Integer type = 1;

    private String content;
    private String contact;

    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public HelpRequestDTO() {}
}
