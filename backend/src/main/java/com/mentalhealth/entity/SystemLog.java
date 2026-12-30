package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class SystemLog extends BaseEntity {

            private Long userId;
      private String action;
      private String detail;
      private String ip;
      private LocalDateTime createTime;

                  public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public String getAction() { return action; }
      public void setAction(String action) { this.action = action; }
      public String getDetail() { return detail; }
      public void setDetail(String detail) { this.detail = detail; }
      public String getIp() { return ip; }
      public void setIp(String ip) { this.ip = ip; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public SystemLog() {}
}
