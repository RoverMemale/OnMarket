package com.onmarket.controller;

import com.onmarket.dto.ApiResponse;
import com.onmarket.entity.Category;
import com.onmarket.repository.CategoryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public ApiResponse<List<Category>> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return ApiResponse.success(categories);
    }

    @GetMapping("/{id}")
    public ApiResponse<Category> getCategoryById(@PathVariable Long id) {
        return categoryRepository.findById(id)
                .map(ApiResponse::success)
                .orElse(ApiResponse.error("分类不存在"));
    }
}
