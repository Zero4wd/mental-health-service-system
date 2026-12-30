package com.mentalhealth.dto;


public class ForgotPasswordDTO {

    private String account;
    private Integer type;

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }

    public ForgotPasswordDTO() {}
}
