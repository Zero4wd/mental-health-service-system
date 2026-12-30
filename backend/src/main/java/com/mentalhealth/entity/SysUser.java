package com.mentalhealth.entity;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;


public class SysUser extends BaseEntity {

            private String username;
      /** 密码哈希仅允许反序列化写入，禁止通过 JSON 接口返回给前端 */
      @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
      private String password;
      private String nickname;
      private String realName;
      private String avatar;
      private Integer gender;
      private String phone;
      private String email;
      private String studentNo;
      private String college;
      private String grade;
      private Integer status;
      private LocalDateTime createTime;
      private LocalDateTime updateTime;

                  public String getUsername() { return username; }
      public void setUsername(String username) { this.username = username; }
      public String getPassword() { return password; }
      public void setPassword(String password) { this.password = password; }
      public String getNickname() { return nickname; }
      public void setNickname(String nickname) { this.nickname = nickname; }
      public String getRealName() { return realName; }
      public void setRealName(String realName) { this.realName = realName; }
      public String getAvatar() { return avatar; }
      public void setAvatar(String avatar) { this.avatar = avatar; }
      public Integer getGender() { return gender; }
      public void setGender(Integer gender) { this.gender = gender; }
      public String getPhone() { return phone; }
      public void setPhone(String phone) { this.phone = phone; }
      public String getEmail() { return email; }
      public void setEmail(String email) { this.email = email; }
      public String getStudentNo() { return studentNo; }
      public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
      public String getCollege() { return college; }
      public void setCollege(String college) { this.college = college; }
      public String getGrade() { return grade; }
      public void setGrade(String grade) { this.grade = grade; }
      public Integer getStatus() { return status; }
      public void setStatus(Integer status) { this.status = status; }
      public LocalDateTime getCreateTime() { return createTime; }
      public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
      public LocalDateTime getUpdateTime() { return updateTime; }
      public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public SysUser() {}
}
