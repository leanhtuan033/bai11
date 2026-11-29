package com.codegym.blog.service;

import com.codegym.blog.model.Category;

import java.util.List;

public interface ICategoryService {
    List<Category> findAll();

    Category findById(Long id);

    void save(Category category);

    void delete(Long id);

    // true nếu đã có danh mục khác (id khác) trùng tên
    boolean isNameTaken(String name, Long currentId);
}
