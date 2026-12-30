package com.mentalhealth.entity;

import java.time.LocalDateTime;

public class Scale extends BaseEntity {

            private String name;
      private Integer type;
      private String description;
      private Integer questionCount;
      private Integer level;
      private Integer status;
      private LocalDateTime createTime;

                  public String getName() { return name; }
      public void setName(String name) { this.name = name; }
      public Integer getType() { return type; }
      public void setType(Integer type) { this.type = type; }
      public String getDescription() { return description; }
      public void setDescription(String description) { this.description = description; }
      public Integer getQuestionCount() { return questionCount; }
      public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }
      public Integer getLevel() { return level; }
      public void setLevel(Integer level) { this.level = level; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Scale() {}
}
