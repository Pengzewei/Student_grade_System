package com.sarms.model;

public class Student {
    private String studentId;
    private String name;
    private String classId;
    private String major;
    private Status status;

    public Student() {}

    public Student(String studentId, String name, String classId, String major, Status status) {
        this.studentId = studentId;
        this.name = name;
        this.classId = classId;
        this.major = major;
        this.status = status;
    }

    // Getters and Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() {
        return studentId + " | " + name + " | " + classId + " | " + major + " | " + status;
    }
}