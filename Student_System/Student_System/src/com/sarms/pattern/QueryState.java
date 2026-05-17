package com.sarms.pattern;

import com.sarms.service.ScoreQueryStatManager;

public interface QueryState {
    void handle(ScoreQueryStatManager manager);
}