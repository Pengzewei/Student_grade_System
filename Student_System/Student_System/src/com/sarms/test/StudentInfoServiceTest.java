package com.sarms.test;

import com.sarms.model.Student;
import com.sarms.model.Status;
import com.sarms.service.StudentInfoServiceImpl;
import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentInfoServiceTest {

    private StudentInfoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new StudentInfoServiceImpl();
        Student s = new Student("T001", "测试学生", "C001", "计算机", Status.NORMAL);
        service.addStudent(s);
    }

    @AfterEach
    void tearDown() {
        service.deleteStudent("T001");
        service.deleteStudent("T002");
        service.deleteStudent("T003");
        System.out.println("测试数据清理完成");
    }

    @Test
    void testAddStudentSuccess() {
        Student s = new Student("T002", "李四", "C001", "计算机", Status.NORMAL);
        assertTrue(service.addStudent(s));
        assertNotNull(service.queryStudent("T002"));
    }

    @Test
    void testAddStudentDuplicate() {
        Student s = new Student("T001", "重复", "C001", "计算机", Status.NORMAL);
        assertFalse(service.addStudent(s));
    }

    @Test
    void testQueryStudent() {
        Student found = service.queryStudent("T001");
        assertNotNull(found);
        assertEquals("测试学生", found.getName());
    }

    @Test
    void testUpdateStudent() {
        Student s = service.queryStudent("T001");
        s.setName("修改后名字");
        assertTrue(service.updateStudent(s));
        assertEquals("修改后名字", service.queryStudent("T001").getName());
    }

    @Test
    void testDeleteStudent() {
        assertTrue(service.deleteStudent("T001"));
        assertNull(service.queryStudent("T001"));
    }

    @Test
    void testSetStatusInvalidStudent() {
        // 演示 assertThrows，实际业务不抛异常，这里强行演示一个异常场景
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            Status.valueOf("INVALID_STATUS");
        });
        assertEquals("No enum constant com.sarms.model.Status.INVALID_STATUS", exception.getMessage());
    }

    @Test
    void testBatchAddStudents() {
        Student s1 = new Student("T002", "王五", "C001", "计算机", Status.NORMAL);
        Student s2 = new Student("T003", "赵六", "C001", "计算机", Status.NORMAL);
        List<Student> list = Arrays.asList(s1, s2);
        int success = service.addStudentBatch(list);
        assertEquals(2, success);
        Student retrieved1 = service.queryStudent("T002");
        Student retrieved2 = service.queryStudent("T003");
        assertNotNull(retrieved1);
        assertNotNull(retrieved2);
        assertNotSame(s1, retrieved1, "添加后获取的对象应该是不同实例");
        assertNotSame(s2, retrieved2);
        assertEquals(s1.getStudentId(), retrieved1.getStudentId());
        assertEquals(s1.getName(), retrieved1.getName());
    }
}