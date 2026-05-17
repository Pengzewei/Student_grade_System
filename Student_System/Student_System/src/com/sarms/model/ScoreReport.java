package com.sarms.model;

import java.util.List;

public class ScoreReport {
    private String content;
    private Student student;

    public String generateReport(Student student, List<Score> scores) {
        StringBuilder sb = new StringBuilder();
        sb.append("Student Report：").append(student.getName()).append("\n");
        for (Score s : scores) {
            sb.append(s.getCourseId()).append(" : ").append(s.getFinalScore()).append("\n");
        }
        this.content = sb.toString();
        return this.content;
    }

    public String getContent() { return content; }
}