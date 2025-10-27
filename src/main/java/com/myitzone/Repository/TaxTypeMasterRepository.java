package com.myitzone.Repository;
import com.myitzone.entity.TaxTypeMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface TaxTypeMasterRepository extends JpaRepository<TaxTypeMaster, Long> {

    Optional<TaxTypeMaster> findByName(String name);

    TaxTypeMaster findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
