package com.myitzone.Repository;
import com.myitzone.entity.UnitConversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UnitConversionRepository extends JpaRepository<UnitConversion, Long> {

    Optional<UnitConversion> findFirstByUnitNameAndCompanyId(String unitName, Long companyId);
}
