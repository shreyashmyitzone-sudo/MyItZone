package com.myitzone.Repository;

import com.myitzone.entity.Company;
import com.myitzone.entity.Godown;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GodownRepository extends JpaRepository<Godown, Long> {

    // 🔹 For searching by name
    Page<Godown> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // 🔹 Check duplicate Godown name for a given company
    boolean existsByNameAndCompany(String name, Company company);

    // 🔹 Get godowns for a company or those that are not linked to any company
    Page<Godown> findByCompanyIdOrCompanyIsNull(Long companyId, Pageable pageable);
}
