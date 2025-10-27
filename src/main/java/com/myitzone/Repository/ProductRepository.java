package com.myitzone.Repository;

import com.myitzone.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findFirstByProductNameAndModuleAndSubModuleName(String name,
                                                                      com.myitzone.entity.AppModule module,
                                                                      String subModuleName);

    Page<Product> findByCompanyId(Long companyId, Pageable pageable);

    Page<Product> findByCompanyIdAndProductNameContainingIgnoreCase(Long companyId, String search, Pageable pageable);

    Page<Product> findByProductNameContainingIgnoreCase(String search, Pageable pageable);

    // Fetch products with related entities to avoid lazy loading issues
    @Query("SELECT p FROM Product p " +
            "LEFT JOIN FETCH p.unit " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.subCategory " +
            "WHERE p.company.id = :companyId")
    Page<Product> findByCompanyIdWithRelations(@Param("companyId") Long companyId, Pageable pageable);

    @Query("SELECT p FROM Product p " +
            "LEFT JOIN FETCH p.unit " +
            "LEFT JOIN FETCH p.category " +
            "LEFT JOIN FETCH p.subCategory " +
            "WHERE p.company.id = :companyId " +
            "AND LOWER(p.productName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Product> findByCompanyIdWithRelationsAndSearch(@Param("companyId") Long companyId,
                                                        @Param("search") String search,
                                                        Pageable pageable);

}