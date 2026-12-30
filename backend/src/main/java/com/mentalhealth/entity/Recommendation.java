package com.mentalhealth.entity;
import java.time.LocalDateTime;


public class Recommendation extends BaseEntity {

            private Long userId;
      private Integer resourceType;
      private Long resourceId;
      private String reason;
      private LocalDateTime createTime;

                  public Long getUserId() { return userId; }
      public void setUserId(Long userId) { this.userId = userId; }
      public Integer getResourceType() { return resourceType; }
      public void setResourceType(Integer resourceType) { this.resourceType = resourceType; }
      public Long getResourceId() { return resourceId; }
      public void setResourceId(Long resourceId) { this.resourceId = resourceId; }
      public String getReason() { return reason; }
      public void setReason(String reason) { this.reason = reason; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Recommendation() {}
}
