package com.mentalhealth.dto;
import java.math.BigDecimal;


public class MoodCheckinDTO {

    private Integer mood;
    private String emotionTags;
    private Integer stressLevel;
    private BigDecimal sleepHours;
    private Integer studyStatus;
    private String description;

    public Integer getMood() { return mood; }
    public void setMood(Integer mood) { this.mood = mood; }
    public String getEmotionTags() { return emotionTags; }
    public void setEmotionTags(String emotionTags) { this.emotionTags = emotionTags; }
    public Integer getStressLevel() { return stressLevel; }
    public void setStressLevel(Integer stressLevel) { this.stressLevel = stressLevel; }
    public BigDecimal getSleepHours() { return sleepHours; }
    public void setSleepHours(BigDecimal sleepHours) { this.sleepHours = sleepHours; }
    public Integer getStudyStatus() { return studyStatus; }
    public void setStudyStatus(Integer studyStatus) { this.studyStatus = studyStatus; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public MoodCheckinDTO() {}
}
