package com.myitzone.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SalesInvoiceItemTaxDto {
    private Long taxId;
    private String taxName;
    private Double taxPercent;
    private Double taxAmount;
    private String stateCentralTax; // CGST, SGST, IGST
}
