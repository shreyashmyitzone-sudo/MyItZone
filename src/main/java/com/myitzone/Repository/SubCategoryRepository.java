package com.myitzone.Repository;

import com.myitzone.entity.AppGroup;
import com.myitzone.entity.Category;
import com.myitzone.entity.SubCategory;
import com.myitzone.entity.SubGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

    // Existing methods
    Page<SubCategory> findByCategory(Category category, Pageable pageable);

    Page<SubCategory> findByCategoryAndNameContainingIgnoreCase(Category category, String name, Pageable pageable);

    List<SubCategory> findByCategoryAndName(Category category, String name);

    // ---------------- NEW ----------------
    // Find all subcategories by company ID (for getAllSubCategories)
    @Query("SELECT sc FROM SubCategory sc WHERE sc.category.company.id = :companyId")
    Page<SubCategory> findByCompanyId(@Param("companyId") Long companyId, Pageable pageable);

    @Query("SELECT sc FROM SubCategory sc WHERE sc.category.company.id = :companyId AND LOWER(sc.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<SubCategory> findByCompanyIdAndNameContaining(@Param("companyId") Long companyId, @Param("search") String search, Pageable pageable);

    Page<SubCategory> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
