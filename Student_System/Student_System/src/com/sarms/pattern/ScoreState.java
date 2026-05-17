package com.sarms.pattern;

import com.sarms.model.Score;

public interface ScoreState {
    void handle(Score score);
}
