package com.myitzone.Repository;
import com.myitzone.entity.GstTaxType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GstTaxTypeRepository extends JpaRepository<GstTaxType, Long> {
}
