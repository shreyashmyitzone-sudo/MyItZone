package com.myitzone.Repository;
import com.myitzone.entity.SalesInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesInvoiceRepository extends JpaRepository<SalesInvoice, Long> {
    boolean existsByInvoiceNumber(String invoiceNumber);
}
