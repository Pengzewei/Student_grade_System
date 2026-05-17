package com.sarms.service;

import com.sarms.model.Student;
import java.util.List;

public class RankCalculator {
    public List<Student> calculateClassRank(String className) {
        // 调用 ScoreQueryStatManager 的方法
    	ScoreQueryStatManager manager = ScoreQueryStatManager.getInstance();
        
        return manager.getGradeRank(className);
    }
}