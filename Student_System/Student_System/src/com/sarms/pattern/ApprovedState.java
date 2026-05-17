package com.sarms.pattern;

import com.sarms.model.Score;

public class ApprovedState implements ScoreState {
    @Override
    public void handle(Score score) {
        score.setStatus(ScoreStatus.APPROVED.name());
        System.out.println("Grades have been reviewed and approved");
    }
}