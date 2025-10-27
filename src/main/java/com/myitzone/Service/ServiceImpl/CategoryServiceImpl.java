package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.dto.CategoryResponseDto;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl {

    private final CategoryRepository categoryRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;

    // ✅ Submodule name for permission checks
    private static final String SUBMODULE_NAME = "Category Master";

    // ---------------- CREATE CATEGORY ----------------
    @Transactional
    public Category createCategory(String username, String categoryName, Long companyId) {

        // ✅ Check CREATE permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.CREATE)) {
            throw new RuntimeException("You do not have permission to create category.");
        }

        // Load Master module
        AppModule masterModule = moduleRepository.findByName("Master")
                .orElseThrow(() -> new RuntimeException("Master module not found"));

        // Load company (nullable)
        Company company = null;
        if (companyId != null) {
            company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new RuntimeException("Company not found"));
        }

        // Check uniqueness
        List<Category> existingCategories = categoryRepository
                .findByNameAndModuleAndSubModuleNameAndCompany(categoryName, masterModule, SUBMODULE_NAME, company);

        if (!existingCategories.isEmpty()) {
            throw new RuntimeException("Category already exists for this company or globally");
        }

        // Determine creator (User or CompanyAdmin)
        Object creatorObj = getUserOrAdminFromUsername(username);
        User creator = null;
        CompanyAdmin adminCreator = null;

        if (creatorObj instanceof User u) {
            creator = u;
        } else if (creatorObj instanceof CompanyAdmin a) {
            adminCreator = a;
        }

        // Create category
        Category category = new Category();
        category.setName(categoryName);
        category.setSubModuleName(SUBMODULE_NAME);
        category.setModule(masterModule);
        category.setCompany(company);

        if (creator != null) {
            category.setCreatedBy(creator);
        } else if (adminCreator != null) {
            category.setCreatedByAdmin(adminCreator);
        }

        categoryRepository.save(category);
        log.info("Category '{}' created for company '{}'", categoryName, company != null ? company.getName() : "GLOBAL");

        return category;
    }

    // ---------------- UPDATE CATEGORY ----------------
    @Transactional
    public Category updateCategory(String username, Long categoryId, String newName, Long companyId) {
        // ✅ Check UPDATE permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.UPDATE)) {
            throw new RuntimeException("You do not have permission to update category.");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        category.setName(newName);
        return categoryRepository.save(category);
    }

    // ---------------- DELETE CATEGORY ----------------
    @Transactional
    public void deleteCategory(String username, Long categoryId, Long companyId) {
        // ✅ Check DELETE permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.DELETE)) {
            throw new RuntimeException("You do not have permission to delete category.");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        categoryRepository.delete(category);
        log.info("Category '{}' deleted by '{}'", category.getName(), username);
    }

    // ---------------- GET ALL CATEGORIES ----------------
    public Page<CategoryResponseDto> getAllCategories(String username, Long companyId, Pageable pageable) {

        // ✅ Check VIEW permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("You do not have permission to view categories.");
        }

        Page<Category> categoriesPage;

        if (companyId != null) {
            // Fetch categories for a specific company (paged)
            categoriesPage = categoryRepository.findByCompanyIdOrCompanyIsNull(companyId, pageable);
        } else {
            // Fetch all categories (paged)
            categoriesPage = categoryRepository.findAll(pageable);
        }

        // Map entities to DTOs
        return categoriesPage.map(cat -> {
            CategoryResponseDto dto = new CategoryResponseDto();
            dto.setId(cat.getId());
            dto.setName(cat.getName());
            dto.setMainModuleName(cat.getModule() != null ? cat.getModule().getName() : null);
            dto.setSubModuleName(cat.getSubModuleName());
            dto.setSubCategoryNames(cat.getSubCategories() != null ?
                    cat.getSubCategories().stream().map(SubCategory::getName).toList() : null);
            return dto;
        });
    }

    // ---------------- HELPER METHODS ----------------
    public Object getUserOrAdminFromUsername(String username) {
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

    public Company getCompanyForAdmin(String username) {
        CompanyAdmin admin = companyAdminRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin not found: " + username));

        Company company = admin.getCompany();
        if (company == null) {
            throw new RuntimeException("Company not assigned to admin: " + username);
        }

        return company;
    }
}
