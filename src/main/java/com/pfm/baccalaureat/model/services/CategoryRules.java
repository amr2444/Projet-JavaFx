package com.pfm.baccalaureat.model.services;

import com.pfm.baccalaureat.model.entities.Category;

public class CategoryRules {

    public static CategoryType resolve(Category c) {
        if (c == null || c.getName() == null) return CategoryType.GENERIC;

        String n = c.getName().trim().toLowerCase();

        if (n.contains("pays")) return CategoryType.COUNTRY;
        if (n.contains("ville")) return CategoryType.CITY;
        if (n.contains("animal")) return CategoryType.ANIMAL;
        if (n.contains("métier") || n.contains("metier") || n.contains("profession")) return CategoryType.JOB;
        if (n.contains("fille")) return CategoryType.FEMALE_NAME;
        if (n.contains("garçon") || n.contains("garcon")) return CategoryType.MALE_NAME;

        return CategoryType.GENERIC;
    }
}
