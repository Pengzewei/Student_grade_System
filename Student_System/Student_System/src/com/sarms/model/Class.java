package com.sarms.model;

public class Class {
    private String classId;
    private String className;
    private String majorId;

    public Class() {}
    public Class(String classId, String className, String majorId) {
        this.classId = classId;
        this.className = className;
        this.majorId = majorId;
    }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getMajorId() { return majorId; }
    public void setMajorId(String majorId) { this.majorId = majorId; }
}