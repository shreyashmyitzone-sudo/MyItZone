package com.myitzone.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesInvoiceDto {

    private Long branchId;
    private LocalDate invoiceDate;
    private Long buyerId;
    private Long consigneeId;
    private String referenceNumber;
    private String paymentTerms;
    private String transportMode;
    private String transportDetails;

    // 🆕 Newly Added Fields
    private String challanNo;
    private LocalDate challanDate;
    private String orderNo;
    private LocalDate orderDate;
    private String vehicleNumber;
    private String dispatchThrough;
    private String kindAttention;
    private Integer creditDays;
    private String siteAddress;
    private String buyerBankDetails;

    private List<SalesInvoiceItemDto> items;
    private List<SalesInvoiceOtherChargeDto> otherCharges;

    private String branchState;
    private String buyerState;
    private Double totalTax;
    private String buyerGstNumber;
    private String branchGstNumber;
}
