package com.sarms.pattern;

import com.sarms.service.ScoreQueryStatManager;

public class NormalQueryState implements QueryState {
    @Override
    public void handle(ScoreQueryStatManager manager) {
        System.out.println("当前为普通查询模式");
        manager.setCurrentState(this);
    }
}