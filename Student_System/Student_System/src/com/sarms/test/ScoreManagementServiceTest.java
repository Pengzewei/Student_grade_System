package com.sarms.test;

import com.sarms.model.Score;
import com.sarms.pattern.ScoreStatus;
import com.sarms.service.ScoreManagementService;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class ScoreManagementServiceTest {

    private ScoreManagementService service;
    private Score testScore;

    @BeforeEach
    void setUp() {
        service = new ScoreManagementService();
        testScore = new Score("SC001", "S001", "CS101", 0, "2025-1");
        testScore.setOriginalScore(85.5);
        service.enterOriginalScore(testScore);
    }

    @AfterEach
    void tearDown() {
        // 清理：没有直接删除方法，只能覆盖或忽略
        System.out.println("成绩管理测试清理完成");
    }

    // 1. 录入成绩后状态验证
    @Test
    void testEnterOriginalScore() {
        Score score = service.getScoreById("SC001");
        assertNotNull(score);
        assertEquals(ScoreStatus.PENDING_REVIEW.name(), score.getStatus());
        assertEquals(0, score.getFinalScore());
        assertEquals(85.5, score.getOriginalScore());
    }

    // 2. 提交审核后状态变化
    @Test
    void testSubmitForReview() {
        boolean submitted = service.submitForReview("SC001");
        assertTrue(submitted);
        Score score = service.getScoreById("SC001");
        assertEquals(ScoreStatus.PENDING_REVIEW.name(), score.getStatus());
    }

    // 3. 审核通过后最终分更新
    @Test
    void testApproveScore() {
        service.submitForReview("SC001");
        boolean approved = service.approveScore("SC001");
        assertTrue(approved);
        Score score = service.getScoreById("SC001");
        assertEquals(ScoreStatus.APPROVED.name(), score.getStatus());
        assertEquals(85.5, score.getFinalScore(), "The final score shall be equal to the original score");
    }

    // 4. 审核拒绝后状态
    @Test
    void testRejectScore() {
        service.submitForReview("SC001");
        boolean rejected = service.rejectScore("SC001");
        assertTrue(rejected);
        Score score = service.getScoreById("SC001");
        assertEquals(ScoreStatus.REJECTED.name(), score.getStatus());
        assertNotEquals(85.5, score.getFinalScore(), "The final score shall remain 0 or unchanged after rejection.");
        assertEquals(0, score.getFinalScore());
    }

    // 5. 修改申请与审核（assertSame 演示）
    @Test
    void testModifyRequestAndApprove() {
        service.submitForReview("SC001");
        service.approveScore("SC001");
        // 提交修改申请
        service.submitModifyRequestWithNewScore("SC001", 95.0, "Revise and correct again");
        boolean approved = service.approveModifyRequest("SC001");
        assertTrue(approved);
        Score score = service.getScoreById("SC001");
        assertEquals(95.0, score.getFinalScore());
        // 演示 assertSame：同一个对象
        Score sameRef = service.getScoreById("SC001");
        assertSame(score, sameRef, "It should be the same Score object");
    }
}