package com.myitzone.Repository;

import com.myitzone.entity.AppModule;
import com.myitzone.entity.AppPackage;
import com.myitzone.entity.SubModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PackageRepository extends JpaRepository<AppPackage, Long> {

    boolean existsByName(String name);

    Optional<AppPackage> findByName(String name);

    // Fetch submodules allowed in a package
    @Query("SELECT DISTINCT s FROM AppPackage p JOIN p.allowedSubModules s WHERE p.id = :packageId")
    List<SubModule> findSubModulesByPackageId(@Param("packageId") Long packageId);

    // Fetch modules by package names
    @Query("SELECT DISTINCT s.parentModule FROM AppPackage p JOIN p.allowedSubModules s " +
            "WHERE p.name IN :packageNames")
    List<AppModule> findModulesByPackageNames(@Param("packageNames") List<String> packageNames);

    // ✅ Delete references from enquiry_selected_packages join table
    @Modifying
    @Query(value = "DELETE FROM enquiry_selected_packages WHERE selected_packages_id = :packageId", nativeQuery = true)
    void deletePackageReferences(@Param("packageId") Long packageId);

    List<AppPackage> findByNameIn(List<String> names);

    @Query("SELECT p FROM AppPackage p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<AppPackage> searchByName(@Param("search") String search, Pageable pageable);
}
