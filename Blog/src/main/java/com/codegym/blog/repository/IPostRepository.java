package com.codegym.blog.repository;

import com.codegym.blog.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPostRepository extends JpaRepository<Post, Long> {

    // Tìm theo tiêu đề (không phân biệt hoa thường), có phân trang và sắp xếp
    Page<Post> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // Tìm theo tiêu đề trong một danh mục
    Page<Post> findByCategoryIdAndTitleContainingIgnoreCase(Long categoryId, String title, Pageable pageable);

    // Kiểm tra danh mục đã có bài viết chưa
    boolean existsByCategoryId(Long categoryId);
}
