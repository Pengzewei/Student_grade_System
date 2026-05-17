package com.sarms.pattern;

import com.sarms.model.Score;

public class PendingReviewState implements ScoreState {
    @Override
    public void handle(Score score) {
        score.setStatus(ScoreStatus.PENDING_REVIEW.name());
        System.out.println("Scores have been submitted for review, Status: Pending Review");
    }
}