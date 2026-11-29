package com.codegym.blog.service.impl;

import com.codegym.blog.model.Post;
import com.codegym.blog.repository.IPostRepository;
import com.codegym.blog.service.IPostService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService implements IPostService {

    private final IPostRepository postRepository;

    public PostService(IPostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public Page<Post> search(String title, Long categoryId, int page, int size, String sortDirection) {
        // Sort: sắp xếp theo thời gian tạo (mặc định mới nhất trước)
        Sort sort = "asc".equalsIgnoreCase(sortDirection)
                ? Sort.by("createdAt").ascending()
                : Sort.by("createdAt").descending();
        // Pageable: phân trang
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sort);

        String keyword = title == null ? "" : title.trim();
        if (categoryId != null) {
            return postRepository.findByCategoryIdAndTitleContainingIgnoreCase(categoryId, keyword, pageable);
        }
        return postRepository.findByTitleContainingIgnoreCase(keyword, pageable);
    }

    @Override
    public List<Post> findAll() {
        return postRepository.findAll(Sort.by("createdAt").descending());
    }

    @Override
    public List<Post> findByCategoryId(Long categoryId) {
        return postRepository.findByCategoryIdAndTitleContainingIgnoreCase(
                categoryId, "", Pageable.unpaged(Sort.by("createdAt").descending())).getContent();
    }

    @Override
    public Post findById(Long id) {
        return postRepository.findById(id).orElse(null);
    }

    @Override
    public void save(Post post) {
        postRepository.save(post);
    }

    @Override
    public void delete(Long id) {
        postRepository.deleteById(id);
    }

    @Override
    public boolean existsByCategoryId(Long categoryId) {
        return postRepository.existsByCategoryId(categoryId);
    }
}
