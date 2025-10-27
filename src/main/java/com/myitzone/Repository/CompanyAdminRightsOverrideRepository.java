package com.myitzone.Repository;
import com.myitzone.entity.CompanyAdminRightsOverride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyAdminRightsOverrideRepository extends JpaRepository<CompanyAdminRightsOverride, Long> {

    // Find specific override record for admin + submodule
    Optional<CompanyAdminRightsOverride> findByCompanyAdminIdAndSubModuleName(Long companyAdminId, String subModuleName);
}
