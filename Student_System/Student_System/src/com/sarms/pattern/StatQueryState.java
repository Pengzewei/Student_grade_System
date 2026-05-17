package com.sarms.pattern;

import com.sarms.service.ScoreQueryStatManager;

public class StatQueryState implements QueryState {
    @Override
    public void handle(ScoreQueryStatManager manager) {
        System.out.println("当前为统计查询模式");
        manager.setCurrentState(this);
    }
}