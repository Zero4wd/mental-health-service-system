package com.mentalhealth.dto;


public class AppointmentDTO {

    private Long counselorId;
    private String appointmentTime;
    private String reason;

    public Long getCounselorId() { return counselorId; }
    public void setCounselorId(Long counselorId) { this.counselorId = counselorId; }
    public String getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public AppointmentDTO() {}
}
