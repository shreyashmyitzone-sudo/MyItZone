package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.CategoryServiceImpl;
import com.myitzone.dto.CategoryResponseDto;
import com.myitzone.dto.CreateCategoryRequest;
import com.myitzone.dto.UpdateCategoryRequest;
import com.myitzone.entity.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryServiceImpl categoryService;

    // ---------------- CREATE CATEGORY ----------------
    @PostMapping("/create")
    public ResponseEntity<String> createCategory(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestBody CreateCategoryRequest request) {

        String username = principal.getUsername();
        String categoryName = request.getCategoryName().trim();
        Long companyId = request.getCompanyId(); // nullable, add to DTO if not present

        try {
            Category created = categoryService.createCategory(username, categoryName, companyId);
            return ResponseEntity.ok("Category created successfully: " + created.getName());
        } catch (RuntimeException e) {
            String message = e.getMessage();
            if (message != null && message.contains("already exists")) {
                return ResponseEntity.status(409).body(message);
            }
            return ResponseEntity.status(400).body(message);
        }
    }

    // ---------------- UPDATE CATEGORY ----------------
    @PutMapping("/update/{categoryId}")
    public ResponseEntity<String> updateCategory(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long categoryId,
            @RequestBody UpdateCategoryRequest request) {

        String username = principal.getUsername();
        Long companyId = request.getCompanyId(); // nullable, add to DTO if not present

        try {
            Category updated = categoryService.updateCategory(username, categoryId, request.getCategoryName().trim(), companyId);
            return ResponseEntity.ok("Category updated successfully: " + updated.getName());
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    // ---------------- DELETE CATEGORY ----------------
    @DeleteMapping("/delete/{categoryId}")
    public ResponseEntity<String> deleteCategory(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long categoryId,
            @RequestParam(required = false) Long companyId) {

        String username = principal.getUsername();

        try {
            categoryService.deleteCategory(username, categoryId, companyId);
            return ResponseEntity.ok("Category deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllCategories(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam(required = false) Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<CategoryResponseDto> categories = categoryService.getAllCategories(principal.getUsername(), companyId, pageable);
            return ResponseEntity.ok(categories);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }
}
