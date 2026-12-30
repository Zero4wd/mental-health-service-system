package com.mentalhealth.dto;


public class UserUpdateDTO {

    private String nickname;
    private String avatar;
    private Integer gender;
    private String phone;
    private String email;
    private String college;
    private String grade;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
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

    public UserUpdateDTO() {}
}
