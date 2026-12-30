package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class HelpRequest extends BaseEntity {

            private Long userId;
      private Integer type;
      private String content;
      private String contact;
      private Integer status;
      private Long handlerId;
      private LocalDateTime createTime;

                  public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Integer getType() { return type; }
      public void setType(Integer type) { this.type = type; }
      public String getContent() { return content; }
      public void setContent(String content) { this.content = content; }
      public String getContact() { return contact; }
      public void setContact(String contact) { this.contact = contact; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }
      public Long getHandlerId() { return handlerId; }
      public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public HelpRequest() {}
}
