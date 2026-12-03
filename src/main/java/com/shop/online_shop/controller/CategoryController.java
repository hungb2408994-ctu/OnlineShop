
package com.shop.online_shop.controller;

import com.shop.online_shop.entity.Category;
import com.shop.online_shop.repository.CategoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Lấy toàn bộ danh sách danh mục từ CategoryRepository.
     */
    @GetMapping
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Tìm danh mục theo ID; trả về 200 OK nếu có hoặc 404 Not Found nếu không tồn tại.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(
            @PathVariable Long id) {

        return categoryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Tạo danh mục mới sau khi kiểm tra tên không rỗng và cắt khoảng trắng hai đầu.
     */
    @PostMapping
    public ResponseEntity<?> addCategory(
            @RequestBody Category category) {

        if (category.getName() == null ||
                category.getName().trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Tên danh mục không được để trống");
        }

        category.setName(category.getName().trim());

        Category savedCategory =
                categoryRepository.save(category);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedCategory);
    }

    /**
     * Cập nhật tên danh mục theo ID; trả về 400 nếu tên rỗng hoặc 404 nếu không tìm thấy.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(
            @PathVariable Long id,
            @RequestBody Category category) {

        if (category.getName() == null ||
                category.getName().trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Tên danh mục không được để trống");
        }

        return categoryRepository.findById(id)
                .map(existingCategory -> {

                    existingCategory.setName(
                            category.getName().trim()
                    );

                    Category updatedCategory =
                            categoryRepository.save(existingCategory);

                    return ResponseEntity.ok(updatedCategory);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Xóa danh mục theo ID nếu tồn tại và trả về 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(
            @PathVariable Long id) {

        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        categoryRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
