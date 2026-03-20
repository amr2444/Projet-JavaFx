package com.pfm.baccalaureat.model.entities;

public class ValidatedWord {
    private int id;
    private String word;
    private String letter;
    private int categoryId;

    public ValidatedWord() {}

    public ValidatedWord(String word, String letter, int categoryId) {
        this.word = word;
        this.letter = letter;
        this.categoryId = categoryId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }

    public String getLetter() { return letter; }
    public void setLetter(String letter) { this.letter = letter; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
}
