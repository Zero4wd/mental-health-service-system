package com.mentalhealth.entity;


public class SelfHelpTool extends BaseEntity {

            private String name;
      private Integer type;
      private String content;
      private String audioUrl;
      private Integer duration;
      private String tags;
      private Integer status;

                  public String getName() { return name; }
      public void setName(String name) { this.name = name; }
      public Integer getType() { return type; }
      public void setType(Integer type) { this.type = type; }
      public String getContent() { return content; }
      public void setContent(String content) { this.content = content; }
      public String getAudioUrl() { return audioUrl; }
      public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
      public Integer getDuration() { return duration; }
      public void setDuration(Integer duration) { this.duration = duration; }
      public String getTags() { return tags; }
      public void setTags(String tags) { this.tags = tags; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }

    public SelfHelpTool() {}
}
