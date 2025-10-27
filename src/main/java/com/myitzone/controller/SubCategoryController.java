package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.SubCategoryServiceImpl;
import com.myitzone.dto.SubCategoryResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subcategories")
@RequiredArgsConstructor
public class SubCategoryController {

    private final SubCategoryServiceImpl subCategoryService;

    public record CreateSubCategoryRequest(String subCategoryName, String mainModuleName, String subModuleName) {}

    public record UpdateSubCategoryRequest(
            Long userId,
            String moduleName,
            String name,
            Long categoryId
    ) {}

    // ---------------- CREATE ----------------
    @PostMapping("/create/{categoryId}")
    public ResponseEntity<String> createSubCategory(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long categoryId,
            @RequestBody CreateSubCategoryRequest request) {

        String username = principal.getUsername();
        subCategoryService.createSubCategory(
                username,
                categoryId,
                request.subCategoryName(),
                request.mainModuleName(),
                request.subModuleName()  // For permission check
        );

        return ResponseEntity.ok("SubCategory created successfully");
    }

    // ---------------- UPDATE ----------------
    @PutMapping("/update/{subCategoryId}")
    public ResponseEntity<String> updateSubCategory(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long subCategoryId,
            @RequestBody UpdateSubCategoryRequest request) {

        String username = principal.getUsername();

        subCategoryService.updateSubCategory(
                username,
                subCategoryId,
                request.name(),
                request.categoryId()
        );

        return ResponseEntity.ok("SubCategory updated successfully");
    }

    // ---------------- DELETE ----------------
    @DeleteMapping("/delete/{subCategoryId}")
    public ResponseEntity<String> deleteSubCategory(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long subCategoryId) {

        String username = principal.getUsername();
        subCategoryService.deleteSubCategory(username, subCategoryId);
        return ResponseEntity.ok("SubCategory deleted successfully");
    }

    // ---------------- GET ALL ----------------
    @GetMapping("/all")
    public ResponseEntity<Page<SubCategoryResponseDto>> getAllSubCategories(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String username = principal.getUsername();
        Pageable pageable = PageRequest.of(page, size);

        Page<SubCategoryResponseDto> subCategories = subCategoryService.getAllSubCategories(
                username, companyId, pageable, search
        );

        return ResponseEntity.ok(subCategories);
    }
}