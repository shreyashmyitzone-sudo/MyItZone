package com.myitzone.Repository;
import com.myitzone.entity.AppModule;
import com.myitzone.entity.GstTaxMaster;
import com.myitzone.entity.StateCentralTax;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GstTaxMasterRepository extends JpaRepository<GstTaxMaster, Long> {

    Page<GstTaxMaster> findByCompanyId(Long companyId, Pageable pageable);

    Page<GstTaxMaster> findByCompanyIdAndTaxNameContainingIgnoreCase(Long companyId, String search, Pageable pageable);

    Page<GstTaxMaster> findByTaxNameContainingIgnoreCase(String search, Pageable pageable);

    Optional<GstTaxMaster> findFirstByTaxNameAndModule_NameAndSubModuleName(String taxName, String moduleName, String subModuleName);

    Optional<GstTaxMaster> findByTaxNameAndStateCentralTax(String taxName, StateCentralTax stateCentralTax);

    Optional<GstTaxMaster> findFirstByCompanyIdAndStateCentralTax(Long companyId, StateCentralTax stateCentralTax);

    List<GstTaxMaster> findByTaxType_Id(Long taxTypeId);
}
