package com.example.ams;
public class StudentCo {
    private String rollNo;
    private String name;
    private String email;
    private String mobile;
    private boolean isPresent;

    // Constructor
    public StudentCo(String rollNo, String name, String email, String mobile, boolean isPresent) {
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.isPresent = isPresent;
    }

    // Getters
    public String getRollNo() {
        return rollNo;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public boolean isPresent() {
        return isPresent;
    }

    // Setters (if needed)
    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public void setPresent(boolean present) {
        isPresent = present;
    }
}

