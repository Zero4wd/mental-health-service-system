package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class Knowledge extends BaseEntity {

            private Long categoryId;
      private String title;
      private String content;
      private String cover;
      private String author;
      private String tags;
      private Integer viewCount;
      private Integer status;
      private LocalDateTime createTime;

                  public Long getCategoryId() { return categoryId; }
      public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
      public String getTitle() { return title; }
      public void setTitle(String title) { this.title = title; }
      public String getContent() { return content; }
      public void setContent(String content) { this.content = content; }
      public String getCover() { return cover; }
      public void setCover(String cover) { this.cover = cover; }
      public String getAuthor() { return author; }
      public void setAuthor(String author) { this.author = author; }
      public String getTags() { return tags; }
      public void setTags(String tags) { this.tags = tags; }
      public Integer getViewCount() { return viewCount; }
      public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Knowledge() {}
}
