package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.myitzone.dto.SalesInvoiceItemTaxDto;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SalesInvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "sales_invoice_id")
    private SalesInvoice salesInvoice;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Double quantity;
    private Double rate;
    private Double discountPercent;
    private Double cashDiscountPercent;

    private Double amountBeforeTax;
    private Double taxPercent;
    private Double taxAmount;
    private Double totalAmount;

    @Transient
    private List<SalesInvoiceItemTaxDto> appliedTaxes; // ✅ transient field for taxes


}
