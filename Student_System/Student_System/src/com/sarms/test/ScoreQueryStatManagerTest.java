package com.sarms.test;

import com.sarms.model.Score;
import com.sarms.model.Student;
import com.sarms.model.Status;
import com.sarms.service.ScoreManagementService;
import com.sarms.service.ScoreQueryStatManager;
import com.sarms.service.StudentInfoServiceImpl;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ScoreQueryStatManagerTest {

    private static ScoreQueryStatManager queryManager;
    private static StudentInfoServiceImpl studentService;
    private static ScoreManagementService scoreMgmt;

    @BeforeEach
    void setUp() {
        queryManager = ScoreQueryStatManager.getInstance();
        studentService = new StudentInfoServiceImpl();
        scoreMgmt = new ScoreManagementService();

        // 准备测试数据：两个学生，同班同课程
        Student s1 = new Student("Q001", "查询学生1", "C001", "计算机", Status.NORMAL);
        Student s2 = new Student("Q002", "查询学生2", "C001", "计算机", Status.NORMAL);
        studentService.addStudent(s1);
        studentService.addStudent(s2);

        Score sc1 = new Score("SQ001", "Q001", "CS101", 0, "2025-1");
        sc1.setOriginalScore(90);
        Score sc2 = new Score("SQ002", "Q002", "CS101", 0, "2025-1");
        sc2.setOriginalScore(70);
        scoreMgmt.enterOriginalScore(sc1);
        scoreMgmt.enterOriginalScore(sc2);
        scoreMgmt.submitForReview("SQ001");
        scoreMgmt.submitForReview("SQ002");
        scoreMgmt.approveScore("SQ001");
        scoreMgmt.approveScore("SQ002");
    }

    @AfterEach
    void tearDown() {
        // 简单清理，因为静态存储，实际测试中最好用不同ID，这里演示无所谓
        System.out.println("Query Statistics Test Cleanup");
    }

    // 1. 测试查询所有成绩
    @Test
    void testQueryAllScores() {
        List<Score> scores = queryManager.queryAllScores("Q001");
        assertNotNull(scores);
        assertEquals(1, scores.size());
        assertEquals(90.0, scores.get(0).getFinalScore());
    }

    // 2. 测试单科成绩
    @Test
    void testQuerySingleCourseScore() {
        Score score = queryManager.querySingleCourseScore("Q002", "CS101");
        assertNotNull(score);
        assertEquals(70.0, score.getFinalScore());
    }

    // 3. 测试班级平均分（使用断言区间）
    @Test
    void testCalculateClassAverage() {
        double avg = queryManager.calculateClassAverage("C001", "CS101");
        assertEquals(80.0, avg, 0.01);
        assertTrue(avg > 75 && avg < 85, "The average score should range from 75 to 85.");
    }

    // 4. 测试分数段分布
    @Test
    void testGetScoreDistribution() {
        Map<String, Integer> dist = queryManager.getScoreDistribution("C001", "CS101");
        assertEquals(1, dist.get("90-100").intValue());
        assertEquals(1, dist.get("70-79").intValue());
        assertEquals(0, dist.get("80-89").intValue());
    }

    // 5. 测试班级排名及 filterPassFail
    @Test
    void testClassRankingAndFilter() {
        List<ScoreQueryStatManager.StudentRank> ranking = queryManager.getClassRanking("C001", "CS101");
        assertEquals(2, ranking.size());
        assertEquals("Q001", ranking.get(0).studentId);
        assertEquals(90.0, ranking.get(0).score);
        assertEquals("Q002", ranking.get(1).studentId);

        List<Score> passList = queryManager.filterPassFail("C001", "CS101", "pass");
        assertEquals(2, passList.size());  // 都≥60
        List<Score> failList = queryManager.filterPassFail("C001", "CS101", "fail");
        assertEquals(0, failList.size());
    }
}