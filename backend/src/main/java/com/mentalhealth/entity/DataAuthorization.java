package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class DataAuthorization extends BaseEntity {

            private Long userId;
      private Long counselorId;
      private Integer dataType;
      private Integer authorized;
      private LocalDateTime authorizeTime;

                  public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Long getCounselorId() { return counselorId; }
      public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
      public Integer getDataType() { return dataType; }
      public void setDataType(Integer dataType) { this.dataType = dataType; }
      public Integer getAuthorized() { return authorized; }
      public void setAuthorized(Integer authorized) { this.authorized = authorized; }
      public LocalDateTime getAuthorizeTime() { return authorizeTime; }
      public void setAuthorizeTime(LocalDateTime authorizeTime) { this.authorizeTime = authorizeTime; }

    public DataAuthorization() {}
}
