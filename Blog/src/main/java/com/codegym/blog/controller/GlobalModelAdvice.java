package com.codegym.blog.controller;

import com.codegym.blog.model.Category;
import com.codegym.blog.service.ICategoryService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;


@ControllerAdvice(assignableTypes = {PostController.class, CategoryController.class})
public class GlobalModelAdvice {

    private final ICategoryService categoryService;

    public GlobalModelAdvice(ICategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @ModelAttribute("menuCategories")
    public List<Category> menuCategories() {
        return categoryService.findAll();
    }
}
