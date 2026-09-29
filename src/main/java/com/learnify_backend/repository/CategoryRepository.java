package com.learnify_backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.learnify_backend.entity.Category;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    // public List<Integer> findAllCategoryIds();
}
