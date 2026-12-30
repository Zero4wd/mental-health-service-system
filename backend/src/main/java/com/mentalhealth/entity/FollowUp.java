package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class FollowUp extends BaseEntity {

            private Long consultationId;
      private Long userId;
      private Long counselorId;
      private LocalDateTime followUpTime;
      private String content;
      private Integer status;

                  public Long getConsultationId() { return consultationId; }
      public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }
      public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Long getCounselorId() { return counselorId; }
      public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
      public LocalDateTime getFollowUpTime() { return followUpTime; }
      public void setFollowUpTime(LocalDateTime followUpTime) { this.followUpTime = followUpTime; }
      public String getContent() { return content; }
      public void setContent(String content) { this.content = content; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }

    public FollowUp() {}
}
