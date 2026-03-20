package com.pfm.baccalaureat.model.services;

import com.pfm.baccalaureat.model.entities.Category;

import java.util.LinkedHashMap;
import java.util.Map;

public class ScoreResult {

    private int totalScore = 0;
    private final Map<Category, Integer> details = new LinkedHashMap<>();

    public void add(Category c, int points) {
        details.put(c, points);
        totalScore += points;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public Map<Category, Integer> getDetails() {
        return details;
    }
}
