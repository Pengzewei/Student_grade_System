package com.sarms.service;

import com.sarms.model.Student;
import com.sarms.model.Status;
import java.util.*;
import java.util.stream.Collectors;

public class StudentInfoServiceImpl implements StudentInfoService {
    private static Map<String, Student> studentStorage = new HashMap<>();

    // 添加单个学生（基础用例）
    @Override
    public boolean addStudent(Student student) {
        if (studentStorage.containsKey(student.getStudentId())) {
            return false;
        }
        Student copy = new Student(
            student.getStudentId(),
            student.getName(),
            student.getClassId(),
            student.getMajor(),
            student.getStatus()
        );
        studentStorage.put(copy.getStudentId(), copy);
        return true;
    }

    // 批量导入学生信息
    @Override
    public int addStudentBatch(List<Student> students) {
        int successCount = 0;
        for (Student s : students) {
            if (addStudent(s)) {   
                successCount++;
            }
        }
        return successCount;
    }

    // 查询单个学生（基础用例）
    @Override
    public Student queryStudent(String studentId) {
        return studentStorage.get(studentId);
    }

    // 批量查询学生信息
    @Override
    public List<Student> queryStudentBatch(List<String> studentIds) {
        List<Student> result = new ArrayList<>();
        for (String id : studentIds) {
            Student s = queryStudent(id); 
            if (s != null) {
                result.add(s);
            }
        }
        return result;
    }

    @Override
    public boolean deleteStudent(String studentId) {
        return studentStorage.remove(studentId) != null;
    }

    @Override
    public boolean updateStudent(Student student) {
        if (!studentStorage.containsKey(student.getStudentId())) {
            return false;
        }
        studentStorage.put(student.getStudentId(), student);
        return true;
    }

    @Override
    public boolean assignClass(String studentId, String classId) {
        Student s = studentStorage.get(studentId);
        if (s == null) return false;
        s.setClassId(classId);
        return true;
    }

    @Override
    public boolean setStatus(String studentId, Status status) {
        Student s = studentStorage.get(studentId);
        if (s == null) return false;
        s.setStatus(status);
        return true;
    }

    @Override
    public List<Student> getStudentsByClass(String classId) {
        return studentStorage.values().stream()
                .filter(s -> s.getClassId().equals(classId))
                .collect(Collectors.toList());
    }

    // 供其他子系统使用的静态方法
    public static Map<String, Student> getAllStudents() {
        return studentStorage;
    }
}