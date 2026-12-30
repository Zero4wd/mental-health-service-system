package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class ConsultationRecord extends BaseEntity {

            private Long appointmentId;
      private Long userId;
      private Long counselorId;
      private String serviceProcess;
      private String summary;
      private LocalDateTime createTime;

                  public Long getAppointmentId() { return appointmentId; }
      public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
      public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Long getCounselorId() { return counselorId; }
      public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
      public String getServiceProcess() { return serviceProcess; }
      public void setServiceProcess(String serviceProcess) { this.serviceProcess = serviceProcess; }
      public String getSummary() { return summary; }
      public void setSummary(String summary) { this.summary = summary; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public ConsultationRecord() {}
}
