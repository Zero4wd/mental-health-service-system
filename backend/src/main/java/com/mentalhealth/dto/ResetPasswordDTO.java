package com.mentalhealth.dto;


public class ResetPasswordDTO {

    private String account;
    private String code;
    private String newPassword;

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }

    public ResetPasswordDTO() {}
}
