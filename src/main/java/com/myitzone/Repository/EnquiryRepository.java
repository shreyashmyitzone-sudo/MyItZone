package com.myitzone.Repository;

import com.myitzone.entity.Company;
import com.myitzone.entity.Enquiry;
import com.myitzone.entity.CompanyRepresentative;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    // Fetch enquiries by representative
    List<Enquiry> findByRepresentative(CompanyRepresentative rep);

    // Fetch the latest enquiry for a company
    Optional<Enquiry> findFirstByCompany_IdOrderByCreatedAtDesc(Long companyId);

    // Fetch all enquiries for a given company
    List<Enquiry> findByCompany_Id(Long companyId);

    // Search by company name with pagination
    Page<Enquiry> findByCompanyNameContainingIgnoreCase(String companyName, Pageable pageable);

    // Search by representative username with pagination
    Page<Enquiry> findByRepresentativeUsernameContainingIgnoreCase(String username, Pageable pageable);

    // Search by company name OR representative username
    Page<Enquiry> findByCompanyNameContainingIgnoreCaseOrRepresentativeUsernameContainingIgnoreCase(
            String companyName, String username, Pageable pageable
    );

    // ✅ Custom exists method: check if a company purchased a package that contains a module/submodule
    @Query("""
        select case when count(e) > 0 then true else false end
        from Enquiry e
        join e.selectedPackages p
        join p.modules m
        join e.selectedSubModules s
        where e.company = :company
          and lower(m.name) = lower(:moduleName)
          and lower(s.name) = lower(:subModuleName)
    """)
    boolean existsByCompanyAndModuleAndSubModule(
            @Param("company") Company company,
            @Param("moduleName") String moduleName,
            @Param("subModuleName") String subModuleName
    );
}