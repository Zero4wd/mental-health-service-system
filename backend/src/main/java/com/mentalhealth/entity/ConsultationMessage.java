package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class ConsultationMessage extends BaseEntity {

            private Long consultationId;
      private Long userId;
      private Long counselorId;
      private String content;
      private Integer msgType;
      private Integer isRead;
      private LocalDateTime createTime;

                  public Long getConsultationId() { return consultationId; }
      public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }
      public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Long getCounselorId() { return counselorId; }
      public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
      public String getContent() { return content; }
      public void setContent(String content) { this.content = content; }
      public Integer getMsgType() { return msgType; }
      public void setMsgType(Integer msgType) { this.msgType = msgType; }
      public Integer getIsRead() { return isRead; }
      public void setIsRead(Integer isRead) { this.isRead = isRead; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public ConsultationMessage() {}
}
