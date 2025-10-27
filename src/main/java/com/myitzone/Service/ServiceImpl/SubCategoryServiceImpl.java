package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.dto.SubCategoryResponseDto;
import com.myitzone.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubCategoryServiceImpl {

    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;

    private static final String SUBMODULE_NAME = "Sub Category Master";

    // ---------------- CREATE ----------------
    @Transactional
    public SubCategory createSubCategory(
            String username,
            Long categoryId,
            String subCategoryName,
            String mainModuleName,
            String subModuleName) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Long companyId = category.getCompany() != null ? category.getCompany().getId() : null;

        // ✅ Permission check like Category
        if (!permissionsService.hasPermission(username, companyId, subModuleName, PermissionsService.Action.CREATE)) {
            throw new RuntimeException("You do not have permission to create subcategory.");
        }

        // Check uniqueness
        List<SubCategory> existing = subCategoryRepository.findByCategoryAndName(category, subCategoryName);
        if (!existing.isEmpty()) {
            throw new RuntimeException("SubCategory already exists under this category");
        }

        // Determine creator
        Object creatorObj = getUserOrAdminFromUsername(username);
        User creator = null;
        if (creatorObj instanceof User u) {
            creator = u;
        }

        SubCategory subCategory = new SubCategory();
        subCategory.setName(subCategoryName);
        subCategory.setCategory(category);
        if (creator != null) subCategory.setCreatedBy(creator);

        subCategoryRepository.save(subCategory);
        return subCategory;
    }

    // ---------------- UPDATE ----------------
    @Transactional
    public SubCategory updateSubCategory(String username, Long subCategoryId, String newName, Long newCategoryId) {

        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));

        Long companyId = subCategory.getCategory().getCompany() != null ? subCategory.getCategory().getCompany().getId() : null;
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.UPDATE)) {
            throw new RuntimeException("You do not have permission to update subcategory.");
        }

        if (newName != null && !newName.isEmpty()) subCategory.setName(newName);

        if (newCategoryId != null) {
            Category newCategory = categoryRepository.findById(newCategoryId)
                    .orElseThrow(() -> new RuntimeException("New Category not found"));
            subCategory.setCategory(newCategory);
        }

        return subCategoryRepository.save(subCategory);
    }

    // ---------------- DELETE ----------------
    @Transactional
    public void deleteSubCategory(String username, Long subCategoryId) {

        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));

        Long companyId = subCategory.getCategory().getCompany() != null ? subCategory.getCategory().getCompany().getId() : null;
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.DELETE)) {
            throw new RuntimeException("You do not have permission to delete subcategory.");
        }

        subCategoryRepository.delete(subCategory);
        log.info("SubCategory '{}' deleted by '{}'", subCategory.getName(), username);
    }

    // ---------------- GET ALL ----------------
    public Page<SubCategoryResponseDto> getAllSubCategories(
            String username,
            Long companyId,        // optional, can be null
            Pageable pageable,
            String search) {

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("You do not have permission to view subcategories.");
        }

        Page<SubCategory> subCategoryPage;

        if (search == null || search.isEmpty()) {
            if (companyId != null) {
                // Fetch subcategories for all categories of this company
                subCategoryPage = subCategoryRepository.findByCompanyId(companyId, pageable);
            } else {
                // Fetch all subcategories without company filter
                subCategoryPage = subCategoryRepository.findAll(pageable);
            }
        } else {
            if (companyId != null) {
                // Fetch subcategories by company and search term
                subCategoryPage = subCategoryRepository.findByCompanyIdAndNameContaining(companyId, search, pageable);
            } else {
                // Fetch all subcategories by search term without company filter
                subCategoryPage = subCategoryRepository.findByCategoryAndNameContainingIgnoreCase(null, search, pageable);
            }
        }

        return subCategoryPage.map(sc -> new SubCategoryResponseDto(
                sc.getId(),
                sc.getName(),
                sc.getCategory() != null ? sc.getCategory().getId() : null,
                sc.getCategory() != null ? sc.getCategory().getName() : null
        ));
    }

    // ---------------- HELPER ----------------
    private Object getUserOrAdminFromUsername(String username) {
        return userRepository.findByUsername(username)
                .map(u -> (Object) u)
                .orElseGet(() ->
                        companyAdminRepository.findByUsername(username)
                                .map(a -> (Object) a)
                                .orElseGet(() ->
                                        superAdminTwoRepository.findByUsername(username)
                                                .orElseThrow(() -> new RuntimeException("User/Admin not found: " + username))
                                )
                );
    }
}
