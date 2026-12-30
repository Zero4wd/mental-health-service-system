package com.mentalhealth.dto;


public class AiPlanGenerateDTO {

    private String goal;
    private Integer cycleDays;

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }
    public Integer getCycleDays() { return cycleDays; }
    public void setCycleDays(Integer cycleDays) { this.cycleDays = cycleDays; }

    public AiPlanGenerateDTO() {}
}
