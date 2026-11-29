package com.codegym.blog.service;

import com.codegym.blog.model.Post;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IPostService {
    // Tìm kiếm theo tiêu đề, lọc theo danh mục (có thể null), phân trang, sắp xếp theo thời gian tạo
    Page<Post> search(String title, Long categoryId, int page, int size, String sortDirection);

    // Toàn bộ bài viết (mới nhất trước) - dùng cho RESTful API
    List<Post> findAll();

    List<Post> findByCategoryId(Long categoryId);

    Post findById(Long id);

    void save(Post post);

    void delete(Long id);

    boolean existsByCategoryId(Long categoryId);
}
