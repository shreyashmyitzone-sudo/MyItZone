package com.myitzone.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesInvoiceItemDto {

    private Long productId;
    private String productName;       // Add this
    private Double quantity;
    private Double rate;
    private Double discount;
    private Double cashDiscountPercent;
    private Double taxPercentage;
    private Double amountBeforeTax;   // Add this
    private Double taxAmount;         // Add this
    private Double totalAmount;       // Add this

    // New field to hold split taxes
    private List<SalesInvoiceItemTaxDto> appliedTaxes;

    private String description; // optional if needed

    private Long taxTypeId;
}
