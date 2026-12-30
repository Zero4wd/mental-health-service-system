package com.mentalhealth.dto;


public class DataAuthorizationDTO {

    private Long counselorId;
    private Integer dataType;
    private Integer authorized;

    public Long getCounselorId() { return counselorId; }
    public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
    public Integer getDataType() { return dataType; }
    public void setDataType(Integer dataType) { this.dataType = dataType; }
    public Integer getAuthorized() { return authorized; }
    public void setAuthorized(Integer authorized) { this.authorized = authorized; }

    public DataAuthorizationDTO() {}
}
