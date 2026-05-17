package com.sarms.service;

import com.sarms.model.*;
import com.sarms.pattern.QueryState;
import java.util.*;
import java.util.stream.Collectors;

public class ScoreQueryStatManager {
    private static ScoreQueryStatManager instance;
    private QueryState currentState;

    private ScoreQueryStatManager() {}

    public static ScoreQueryStatManager getInstance() {
        if (instance == null) {
            instance = new ScoreQueryStatManager();
        }
        return instance;
    }

    public void setCurrentState(QueryState state) {
        this.currentState = state;
    }

    public QueryState getCurrentState() {
        return currentState;
    }

    // 学生查询所有个人成绩
    public List<Score> queryAllScores(String studentId) {
        return ScoreManagementService.getAllScores().values().stream()
                .filter(s -> s.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    // 查询单科成绩
    public Score querySingleCourseScore(String studentId, String courseId) {
        return ScoreManagementService.getAllScores().values().stream()
                .filter(s -> s.getStudentId().equals(studentId) && s.getCourseId().equals(courseId))
                .findFirst().orElse(null);
    }

    // 教师计算班级某课程平均分
    public double calculateClassAverage(String classId, String courseId) {
        List<Student> students = StudentInfoServiceImpl.getAllStudents().values().stream()
                .filter(s -> s.getClassId().equals(classId))
                .collect(Collectors.toList());
        double sum = 0;
        int count = 0;
        for (Student s : students) {
            Score sc = querySingleCourseScore(s.getStudentId(), courseId);
            if (sc != null) {
                sum += sc.getFinalScore();
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    // 分数段分布
    public Map<String, Integer> getScoreDistribution(String classId, String courseId) {
        List<Student> students = StudentInfoServiceImpl.getAllStudents().values().stream()
                .filter(s -> s.getClassId().equals(classId))
                .collect(Collectors.toList());
        Map<String, Integer> dist = new HashMap<>();
        dist.put("0-59", 0); dist.put("60-69", 0); dist.put("70-79", 0); dist.put("80-89", 0); dist.put("90-100", 0);
        for (Student s : students) {
            Score sc = querySingleCourseScore(s.getStudentId(), courseId);
            if (sc != null) {
                double val = sc.getFinalScore();
                if (val < 60) dist.put("0-59", dist.get("0-59") + 1);
                else if (val < 70) dist.put("60-69", dist.get("60-69") + 1);
                else if (val < 80) dist.put("70-79", dist.get("70-79") + 1);
                else if (val < 90) dist.put("80-89", dist.get("80-89") + 1);
                else dist.put("90-100", dist.get("90-100") + 1);
            }
        }
        return dist;
    }

    // 排名计算
    public List<Student> getGradeRank(String grade) {
        // 简化：按某课程平均分排名，这里只返回学生列表按学号
        return new ArrayList<>(StudentInfoServiceImpl.getAllStudents().values());
    }
 // 班级最高分
    public double getClassMaxScore(String classId, String courseId) {
        List<Score> scores = getScoresByClassAndCourse(classId, courseId);
        return scores.stream().mapToDouble(Score::getFinalScore).max().orElse(0);
    }

    // 班级最低分
    public double getClassMinScore(String classId, String courseId) {
        List<Score> scores = getScoresByClassAndCourse(classId, courseId);
        return scores.stream().mapToDouble(Score::getFinalScore).min().orElse(0);
    }

    // 班级成绩排名 (返回 StudentRank 列表)
    public List<StudentRank> getClassRanking(String classId, String courseId) {
        List<Score> scores = getScoresByClassAndCourse(classId, courseId);
        scores.sort((a,b) -> Double.compare(b.getFinalScore(), a.getFinalScore()));
        List<StudentRank> ranking = new ArrayList<>();
        for (Score s : scores) {
            Student stu = StudentInfoServiceImpl.getAllStudents().get(s.getStudentId());
            ranking.add(new StudentRank(s.getStudentId(), stu != null ? stu.getName() : "未知", s.getFinalScore()));
        }
        return ranking;
    }

    // 筛选及格/不及格
    public List<Score> filterPassFail(String classId, String courseId, String type) {
        List<Score> scores = getScoresByClassAndCourse(classId, courseId);
        boolean wantPass = "pass".equalsIgnoreCase(type);
        return scores.stream().filter(s -> wantPass ? s.getFinalScore() >= 60 : s.getFinalScore() < 60).collect(Collectors.toList());
    }

    // 辅助：获取班级某课程的所有成绩
    private List<Score> getScoresByClassAndCourse(String classId, String courseId) {
        List<Score> result = new ArrayList<>();
        for (Score s : ScoreManagementService.getAllScores().values()) {
            Student stu = StudentInfoServiceImpl.getAllStudents().get(s.getStudentId());
            if (stu != null && stu.getClassId().equals(classId) && s.getCourseId().equals(courseId)) {
                result.add(s);
            }
        }
        return result;
    }

    // 内部类
    public static class StudentRank {
        public String studentId;
        public String studentName;
        public double score;
        public StudentRank(String id, String name, double score) {
            this.studentId = id;
            this.studentName = name;
            this.score = score;
        }
    }
}