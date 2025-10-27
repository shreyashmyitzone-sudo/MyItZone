package com.myitzone.Repository;
import com.myitzone.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UnitMasterRepository extends JpaRepository<UnitMaster, Long> {

    Optional<UnitMaster> findFirstByUnitNameAndModuleAndSubModuleName(String unitName, AppModule module, String subModuleName);

    Optional<UnitMaster> findFirstByUnitNameAndModuleAndSubModuleNameAndCompany(
            String unitName, AppModule module, String subModuleName, Company company);

    Page<UnitMaster> findByCompanyId(Long companyId, Pageable pageable);

    Page<UnitMaster> findByCompanyIdAndUnitNameContainingIgnoreCase(Long companyId, String unitName, Pageable pageable);

    Page<UnitMaster> findByUnitNameContainingIgnoreCase(String unitName, Pageable pageable);
}
