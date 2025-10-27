package com.myitzone.Repository;
import com.myitzone.entity.SalesInvoiceOtherCharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesInvoiceOtherChargeRepository extends JpaRepository<SalesInvoiceOtherCharge, Long> {
}
