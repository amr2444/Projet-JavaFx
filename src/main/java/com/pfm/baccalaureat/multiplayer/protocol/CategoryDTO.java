package com.pfm.baccalaureat.multiplayer.protocol;

public class CategoryDTO {
    public int id;
    public String name;

    public CategoryDTO(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public CategoryDTO() {} // important pour Gson
}
