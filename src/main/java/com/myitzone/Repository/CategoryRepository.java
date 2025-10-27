package com.myitzone.Repository;

import com.myitzone.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // ----------------- Basic finders -----------------
    List<Category> findByCreatedBy(User user);

    Page<Category> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Category> findByCompany(Company company, Pageable pageable);

    Page<Category> findByCompanyAndNameContainingIgnoreCase(Company company, String name, Pageable pageable);

    Page<Category> findByCompanyId(Long companyId, Pageable pageable);

    Page<Category> findByCompanyIdAndNameContainingIgnoreCase(Long companyId, String name, Pageable pageable);

    Page<Category> findByCompanyIdOrCompanyIsNull(Long companyId, Pageable pageable);

    Page<Category> findByCompanyIdOrCompanyIsNullAndNameContainingIgnoreCase(Long companyId, String name, Pageable pageable);

    // ----------------- Unique checks with DISTINCT -----------------
    @Query("SELECT DISTINCT c FROM Category c WHERE c.name = :name AND c.module = :module AND c.subModuleName = :subModuleName AND c.company = :company")
    Optional<Category> findFirstDistinctByNameAndModuleAndSubModuleNameAndCompany(
            @Param("name") String name,
            @Param("module") AppModule module,
            @Param("subModuleName") String subModuleName,
            @Param("company") Company company
    );

    @Query("SELECT DISTINCT c FROM Category c WHERE c.name = :name AND c.module = :module AND c.subModuleName = :subModuleName")
    Optional<Category> findFirstDistinctByNameAndModuleAndSubModuleName(
            @Param("name") String name,
            @Param("module") AppModule module,
            @Param("subModuleName") String subModuleName
    );

    @Query("SELECT DISTINCT c FROM Category c WHERE c.name = :name AND c.module = :module AND c.subModuleName = :subModuleName AND c.company = :company")
    List<Category> findDistinctByNameAndModuleAndSubModuleNameAndCompany(
            @Param("name") String name,
            @Param("module") AppModule module,
            @Param("subModuleName") String subModuleName,
            @Param("company") Company company
    );

    @Query("SELECT DISTINCT c FROM Category c WHERE c.name = :name AND c.module = :module AND c.subModuleName = :subModuleName")
    List<Category> findDistinctByNameAndModuleAndSubModuleName(
            @Param("name") String name,
            @Param("module") AppModule module,
            @Param("subModuleName") String subModuleName
    );

    List<Category> findByNameAndModuleAndSubModuleNameAndCompany(
            String name, AppModule module, String subModuleName, Company company
    );
}