package com.mentalhealth.entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


public class MoodCheckin extends BaseEntity {

            private Long userId;
      private Integer mood;
      private String emotionTags;
      private Integer stressLevel;
      private BigDecimal sleepHours;
      private Integer studyStatus;
      private String description;
      private LocalDate checkinDate;
      private LocalDateTime createTime;

                  public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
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
      public LocalDate getCheckinDate() { return checkinDate; }
      public void setCheckinDate(LocalDate checkinDate) { this.checkinDate = checkinDate; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public MoodCheckin() {}
}
