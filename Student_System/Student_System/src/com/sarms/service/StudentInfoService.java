package com.sarms.service;

import com.sarms.model.Student;
import com.sarms.model.Status;
import java.util.List;

public interface StudentInfoService {
    boolean addStudent(Student student);
    int addStudentBatch(List<Student> students);    
    boolean deleteStudent(String studentId);
    boolean updateStudent(Student student);
    Student queryStudent(String studentId);
    List<Student> queryStudentBatch(List<String> studentIds); 
    boolean assignClass(String studentId, String classId);
    boolean setStatus(String studentId, Status status);
    List<Student> getStudentsByClass(String classId);
}