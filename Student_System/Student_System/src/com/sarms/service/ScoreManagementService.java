package com.sarms.service;

import com.sarms.model.Score;
import com.sarms.pattern.*;
import java.util.*;

public class ScoreManagementService {
    private static Map<String, Score> scoreStorage = new HashMap<>();
    // 存储修改申请：key=scoreId, value=申请的新成绩
    private static Map<String, Double> pendingModifyRequests = new HashMap<>();
    private static List<ScoreRecordLog> recordLogs = new ArrayList<>();

    public boolean enterOriginalScore(Score score) {
        score.setStatus(ScoreStatus.PENDING_REVIEW.name());
        score.setFinalScore(0);
        scoreStorage.put(score.getScoreId(), score);
        recordLog("录入原始成绩", score.getScoreId());
        return true;
    }

    public boolean submitForReview(String scoreId) {
        Score score = scoreStorage.get(scoreId);
        if (score == null) return false;
        ScoreState state = new PendingReviewState();
        state.handle(score);
        recordLog("提交审核", scoreId);
        return true;
    }

    public boolean approveScore(String scoreId) {
        Score score = scoreStorage.get(scoreId);
        if (score == null) return false;
        score.setFinalScore(score.getOriginalScore());
        ScoreState state = new ApprovedState();
        state.handle(score);
        recordLog("审核通过", scoreId);
        return true;
    }

    public boolean rejectScore(String scoreId) {
        Score score = scoreStorage.get(scoreId);
        if (score == null) return false;
        ScoreState state = new RejectedState();
        state.handle(score);
        recordLog("审核拒绝", scoreId);
        return true;
    }

    // 提交修改申请（包含新成绩）
    public void submitModifyRequestWithNewScore(String scoreId, double newScore, String reason) {
        pendingModifyRequests.put(scoreId, newScore);
        recordLog("提交修改申请，新成绩=" + newScore + "，原因=" + reason, scoreId);
        System.out.println("The modification application has been recorded and is pending administrator review.。");
    }

    // 管理员通过修改申请，更新成绩
    public boolean approveModifyRequest(String scoreId) {
        if (!pendingModifyRequests.containsKey(scoreId)) return false;
        Double newScore = pendingModifyRequests.get(scoreId);
        Score score = scoreStorage.get(scoreId);
        if (score == null) return false;
        score.setFinalScore(newScore);
        score.setOriginalScore(newScore);  // 同时更新原始分
        pendingModifyRequests.remove(scoreId);
        recordLog("修改申请已通过，成绩更新为" + newScore, scoreId);
        return true;
    }

    // 管理员拒绝修改申请
    public void rejectModifyRequest(String scoreId) {
        pendingModifyRequests.remove(scoreId);
        recordLog("修改申请被拒绝", scoreId);
    }

    private void recordLog(String operation, String targetId) {
        ScoreRecordLog log = new ScoreRecordLog(UUID.randomUUID().toString(), operation, new Date(), targetId);
        recordLogs.add(log);
    }

    public Score getScoreById(String scoreId) {
        return scoreStorage.get(scoreId);
    }

    public static Map<String, Score> getAllScores() {
        return scoreStorage;
    }
}

// 辅助日志类（若已存在则无需重复定义）
class ScoreRecordLog {
    String logId;
    String operation;
    Date time;
    String targetId;
    public ScoreRecordLog(String logId, String operation, Date time, String targetId) {
        this.logId = logId;
        this.operation = operation;
        this.time = time;
        this.targetId = targetId;
    }
}