package com.mentalhealth.dto;


public class AdminUserUpdateDTO {

    private String nickname;
    private String realName;
    private Integer gender;
    private String phone;
    private String email;
    private String college;
    private String grade;
    private String studentNo;
    private Integer status;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public AdminUserUpdateDTO() {}
}
