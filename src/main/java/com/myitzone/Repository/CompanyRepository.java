package com.myitzone.Repository;
import com.myitzone.entity.Company;
import com.myitzone.entity.CompanyAdmin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByUrlSlug(String urlSlug);

    Optional<Company> findByEmail(String email);

    Optional<Company> findByAdminUsername(String adminUsername);

    Optional<Company> findByName(String name);

    Page<Company> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Company> findByStatusAndNameContainingIgnoreCase(String status, String name, Pageable pageable);
}
