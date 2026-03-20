package com.pfm.baccalaureat.model.dao;

public interface WordDAO {
    boolean exists(String word, String letter, int categoryId);
    void insert(String word, String letter, int categoryId);
    int clearAll();
}
