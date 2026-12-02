package com.skillbridge.model;

import java.sql.Timestamp;

/**
 * Student entity representing a registered student in skillbridge_db.students.
 */
public class Student {

    private int studentId;
    private String fullName;
    private String email;
    private String passwordHash;
    private String course;
    private int semester;
    private Timestamp createdAt;

    public Student() {
    }

    public Student(int studentId, String fullName, String email, String course, int semester) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.course = course;
        this.semester = semester;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getInitials() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "SB";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
