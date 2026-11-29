package com.codegym.blog.config;

import com.codegym.blog.model.Category;
import com.codegym.blog.model.Post;
import com.codegym.blog.repository.ICategoryRepository;
import com.codegym.blog.repository.IPostRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ICategoryRepository categoryRepository;
    private final IPostRepository postRepository;

    public DataInitializer(ICategoryRepository categoryRepository, IPostRepository postRepository) {
        this.categoryRepository = categoryRepository;
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category tech = categoryRepository.save(new Category("Công nghệ"));
        Category life = categoryRepository.save(new Category("Đời sống"));
        Category travel = categoryRepository.save(new Category("Du lịch"));
        categoryRepository.save(new Category("Ẩm thực")); // danh mục chưa có bài viết

        String[][] samples = {
                {"Giới thiệu Spring Boot", "Spring Boot giúp tạo ứng dụng Spring nhanh chóng với cấu hình tối thiểu.", "t"},
                {"RESTful API là gì?", "RESTful API là kiểu thiết kế API dựa trên HTTP, trả dữ liệu dạng JSON.", "t"},
                {"Spring Data JPA cơ bản", "Spring Data JPA giúp truy vấn database mà không cần viết nhiều code SQL.", "t"},
                {"Phân trang với Pageable", "Pageable cho phép chia danh sách thành từng trang nhỏ để hiển thị.", "t"},
                {"Thói quen buổi sáng tốt cho sức khỏe", "Dậy sớm, uống nước và vận động nhẹ giúp bạn có ngày mới đầy năng lượng.", "l"},
                {"Cân bằng công việc và cuộc sống", "Đặt ranh giới rõ ràng giữa giờ làm việc và thời gian nghỉ ngơi.", "l"},
                {"Cách quản lý thời gian hiệu quả", "Lập danh sách việc cần làm và ưu tiên những việc quan trọng trước.", "l"},
                {"Kinh nghiệm du lịch Đà Nẵng", "Đà Nẵng có biển đẹp, cầu Rồng, bán đảo Sơn Trà và nhiều món ăn hấp dẫn.", "v"},
                {"Một ngày ở Hội An", "Dạo phố cổ, thả đèn hoa đăng và thưởng thức cao lầu là trải nghiệm không nên bỏ qua.", "v"},
                {"Du lịch Phú Quốc mùa nào đẹp?", "Mùa khô từ tháng 11 đến tháng 4 là thời điểm lý tưởng để đi biển.", "v"},
                {"Sắp xếp bài viết với Sort", "Sort cho phép sắp xếp kết quả truy vấn theo một hoặc nhiều trường.", "t"},
                {"Làm việc từ xa hiệu quả", "Tạo không gian làm việc riêng và giữ giờ giấc cố định khi làm việc tại nhà.", "l"},
        };
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < samples.length; i++) {
            Post post = new Post();
            post.setTitle(samples[i][0]);
            post.setContent(samples[i][1]);
            post.setCreatedAt(now.minusHours(samples.length - i)); // bài sau mới hơn bài trước
            post.setCategory(switch (samples[i][2]) {
                case "t" -> tech;
                case "l" -> life;
                default -> travel;
            });
            postRepository.save(post);
        }
    }
}
