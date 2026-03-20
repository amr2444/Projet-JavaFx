package com.pfm.baccalaureat.model.dao;

import com.pfm.baccalaureat.model.entities.Category;
import java.util.List;

public interface CategoryDAO {
    void add(Category c);
    void update(Category c);
    void delete(int id);
    List<Category> getAll();
}
