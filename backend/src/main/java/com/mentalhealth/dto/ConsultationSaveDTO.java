package com.mentalhealth.dto;


public class ConsultationSaveDTO {

    private Long appointmentId;
    private String serviceProcess;
    private String summary;

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
    public String getServiceProcess() { return serviceProcess; }
    public void setServiceProcess(String serviceProcess) { this.serviceProcess = serviceProcess; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public ConsultationSaveDTO() {}
}
