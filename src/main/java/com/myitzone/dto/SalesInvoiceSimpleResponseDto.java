package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesInvoiceSimpleResponseDto {

    private Long id;
    private String invoiceNumber;
    private LocalDate invoiceDate;
    private String branchName;
    private String buyerName;
    private String consigneeName;
    private String referenceNumber;
    private String paymentTerms;
    private List<SalesInvoiceItemDto> items;        // add this
    private List<SalesInvoiceOtherChargeDto> otherCharges; // add this
    private Double totalAmount;
    private Double taxAmount;
}
