package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class ContentReview extends BaseEntity {

            private Integer contentType;
      private Long contentId;
      private Integer status;
      private Long reviewerId;
      private String reviewComment;
      private LocalDateTime reviewTime;

                  public Integer getContentType() { return contentType; }
      public void setContentType(Integer contentType) { this.contentType = contentType; }
      public Long getContentId() { return contentId; }
      public void setContentId(Long contentId) { this.contentId = contentId; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }
      public Long getReviewerId() { return reviewerId; }
      public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }
      public String getReviewComment() { return reviewComment; }
      public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
      public LocalDateTime getReviewTime() { return reviewTime; }
      public void setReviewTime(LocalDateTime reviewTime) { this.reviewTime = reviewTime; }

    public ContentReview() {}
}
