package com.sarms.pattern;

import com.sarms.model.Score;

public class RejectedState implements ScoreState {
    @Override
    public void handle(Score score) {
        score.setStatus(ScoreStatus.REJECTED.name());
        System.out.println("Grade review rejected");
    }
}