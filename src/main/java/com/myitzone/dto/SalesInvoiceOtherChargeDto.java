package com.myitzone.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesInvoiceOtherChargeDto {
    private Long otherAccountId;
    private Double amount;
    private String description;
    private Double taxPercent;
    private Double taxAmount;
    private Double totalAmount;
}
