package com.codegym.blog.controller;

import com.codegym.blog.model.Category;
import com.codegym.blog.model.Post;
import com.codegym.blog.service.ICategoryService;
import com.codegym.blog.service.IPostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PostController {

    private final IPostService postService;
    private final ICategoryService categoryService;

    public PostController(IPostService postService, ICategoryService categoryService) {
        this.postService = postService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/posts";
    }


    @GetMapping("/posts")
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "5") int size,
                       @RequestParam(defaultValue = "") String title,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "desc") String sort,
                       Model model) {
        Page<Post> posts = postService.search(title, categoryId, page, size, sort);
        model.addAttribute("posts", posts);
        model.addAttribute("size", size);
        model.addAttribute("title", title);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("sort", sort);
        return "posts/list";
    }


    @GetMapping("/posts/{id}")
    public String detail(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Post post = postService.findById(id);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết!");
            return "redirect:/posts";
        }
        model.addAttribute("post", post);
        model.addAttribute("selectedCategoryId", post.getCategory().getId());
        return "posts/detail";
    }

    @GetMapping("/posts/create")
    public String showCreateForm(Model model) {
        Post post = new Post();
        post.setCategory(new Category());
        model.addAttribute("post", post);
        return "posts/form";
    }

    @PostMapping("/posts/create")
    public String create(@Valid @ModelAttribute("post") Post post,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        checkCategory(post, bindingResult);
        if (bindingResult.hasErrors()) {
            return "posts/form";
        }
        postService.save(post);
        redirectAttributes.addFlashAttribute("message", "Thêm bài viết thành công!");
        return "redirect:/posts";
    }

    @GetMapping("/posts/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Post post = postService.findById(id);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết!");
            return "redirect:/posts";
        }
        model.addAttribute("post", post);
        return "posts/form";
    }

    @PostMapping("/posts/{id}/edit")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute("post") Post post,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        post.setId(id);
        checkCategory(post, bindingResult);
        if (bindingResult.hasErrors()) {
            return "posts/form";
        }
        postService.save(post);
        redirectAttributes.addFlashAttribute("message", "Cập nhật bài viết thành công!");
        return "redirect:/posts";
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        if (postService.findById(id) == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết!");
        } else {
            postService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Xóa bài viết thành công!");
        }
        return "redirect:/posts";
    }

    @ModelAttribute("categories")
    public java.util.List<Category> categories() {
        return categoryService.findAll();
    }

    private void checkCategory(Post post, BindingResult bindingResult) {
        Long categoryId = post.getCategory() == null ? null : post.getCategory().getId();
        if (categoryId == null || categoryService.findById(categoryId) == null) {
            if (post.getCategory() == null) {
                post.setCategory(new Category());
            }
            bindingResult.rejectValue("category", "required", "Vui lòng chọn danh mục");
        }
    }
}
