package com.mentalhealth.entity;


public class SysPermission extends BaseEntity {

            private String permName;
      private String permCode;
      private Integer permType;
      private Long parentId;

                  public String getPermName() { return permName; }
      public void setPermName(String permName) { this.permName = permName; }
      public String getPermCode() { return permCode; }
      public void setPermCode(String permCode) { this.permCode = permCode; }
      public Integer getPermType() { return permType; }
      public void setPermType(Integer permType) { this.permType = permType; }
      public Long getParentId() { return parentId; }
      public void setParentId(Long parentId) { this.parentId = parentId; }

    public SysPermission() {}
}
