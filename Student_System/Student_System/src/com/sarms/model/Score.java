package com.sarms.model;

import java.util.Date;

public class Score {
    private String scoreId;
    private String studentId;
    private String courseId;
    private String semester;
    private String examType;        // 期中/期末/平时
    private double originalScore;   // 原始分
    private double makeupScore;     // 补考分
    private double retakeScore;     // 重修分
    private double finalScore;      // 最终分
    private String status;          // pending_review, approved, rejected
    private Date createTime;
    private Date updateTime;

    public Score() {}

    // 简化构造
    public Score(String scoreId, String studentId, String courseId, double finalScore, String semester) {
        this.scoreId = scoreId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.finalScore = finalScore;
        this.semester = semester;
        this.status = "approved";
    }

    // Getters and Setters
    public String getScoreId() { return scoreId; }
    public void setScoreId(String scoreId) { this.scoreId = scoreId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
    public double getOriginalScore() { return originalScore; }
    public void setOriginalScore(double originalScore) { this.originalScore = originalScore; }
    public double getMakeupScore() { return makeupScore; }
    public void setMakeupScore(double makeupScore) { this.makeupScore = makeupScore; }
    public double getRetakeScore() { return retakeScore; }
    public void setRetakeScore(double retakeScore) { this.retakeScore = retakeScore; }
    public double getFinalScore() { return finalScore; }
    public void setFinalScore(double finalScore) { this.finalScore = finalScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}