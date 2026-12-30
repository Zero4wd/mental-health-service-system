package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class Appointment extends BaseEntity {

            private Long userId;
      private Long counselorId;
      private LocalDateTime appointmentTime;
      private String reason;
      private Integer status;
      private String cancelReason;
      private LocalDateTime createTime;

                  public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Long getCounselorId() { return counselorId; }
      public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
      public LocalDateTime getAppointmentTime() { return appointmentTime; }
      public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }
      public String getReason() { return reason; }
      public void setReason(String reason) { this.reason = reason; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }
      public String getCancelReason() { return cancelReason; }
      public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Appointment() {}
}
