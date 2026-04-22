package com.onmarket.controller;

import com.onmarket.dto.ApiResponse;
import com.onmarket.entity.Category;
import com.onmarket.entity.Product;
import com.onmarket.repository.CategoryRepository;
import com.onmarket.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // ==================== 商品管理 ====================

    @GetMapping("/products")
    public ApiResponse<List<Product>> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return ApiResponse.success(products);
    }

    @PostMapping("/products")
    public ApiResponse<Product> createProduct(@RequestBody Product product) {
        product.setActive(true);
        Product saved = productRepository.save(product);
        return ApiResponse.success("商品创建成功", saved);
    }

    @PutMapping("/products/{id}")
    public ApiResponse<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product existingProduct = productRepository.findById(id).orElse(null);
        if (existingProduct == null) {
            return ApiResponse.error("商品不存在");
        }
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStock(product.getStock());
        existingProduct.setImageUrl(product.getImageUrl());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setActive(product.getActive() != null ? product.getActive() : true);

        Product updated = productRepository.save(existingProduct);
        return ApiResponse.success("商品更新成功", updated);
    }

    @DeleteMapping("/products/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ApiResponse.error("商品不存在");
        }
        productRepository.deleteById(id);
        return ApiResponse.success("商品删除成功", null);
    }

    // ==================== 分类管理 ====================

    @GetMapping("/categories")
    public ApiResponse<List<Category>> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return ApiResponse.success(categories);
    }

    @PostMapping("/categories")
    public ApiResponse<Category> createCategory(@RequestBody Category category) {
        Category saved = categoryRepository.save(category);
        return ApiResponse.success("分类创建成功", saved);
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        Category existingCategory = categoryRepository.findById(id).orElse(null);
        if (existingCategory == null) {
            return ApiResponse.error("分类不存在");
        }
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());
        existingCategory.setImageUrl(category.getImageUrl());

        Category updated = categoryRepository.save(existingCategory);
        return ApiResponse.success("分类更新成功", updated);
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            return ApiResponse.error("分类不存在");
        }
        categoryRepository.deleteById(id);
        return ApiResponse.success("分类删除成功", null);
    }
}
