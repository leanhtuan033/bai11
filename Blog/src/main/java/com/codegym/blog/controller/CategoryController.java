package com.codegym.blog.controller;

import com.codegym.blog.model.Category;
import com.codegym.blog.service.ICategoryService;
import com.codegym.blog.service.IPostService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CategoryController {

    private final ICategoryService categoryService;
    private final IPostService postService;

    public CategoryController(ICategoryService categoryService, IPostService postService) {
        this.categoryService = categoryService;
        this.postService = postService;
    }

    @GetMapping("/categories")
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories/list";
    }

    // Tạo mới
    @GetMapping("/categories/create")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping("/categories/create")
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasFieldErrors("name") && categoryService.isNameTaken(category.getName(), null)) {
            bindingResult.rejectValue("name", "duplicate", "Tên danh mục đã tồn tại");
        }
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }
        category.setName(category.getName().trim());
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Thêm danh mục thành công!");
        return "redirect:/categories";
    }

    //Chỉnh sửa
    @GetMapping("/categories/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryService.findById(id);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục!");
            return "redirect:/categories";
        }
        model.addAttribute("category", category);
        return "categories/form";
    }

    @PostMapping("/categories/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("category") Category category,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        category.setId(id);
        if (!bindingResult.hasFieldErrors("name") && categoryService.isNameTaken(category.getName(), id)) {
            bindingResult.rejectValue("name", "duplicate", "Tên danh mục đã tồn tại");
        }
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }
        category.setName(category.getName().trim());
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Cập nhật danh mục thành công!");
        return "redirect:/categories";
    }

    // Xóa
    @PostMapping("/categories/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        if (categoryService.findById(id) == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục!");
        } else if (postService.existsByCategoryId(id)) {
            // Danh mục đang có bài viết thì không cho xóa
            redirectAttributes.addFlashAttribute("error", "Không thể xóa danh mục đang có bài viết!");
        } else {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Xóa danh mục thành công!");
        }
        return "redirect:/categories";
    }
}
