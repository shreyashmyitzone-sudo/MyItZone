package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HSNCodeRequest {
    private Long hsnCode;
    private String itemType;
    private String description;

    // Optional: select from existing GST tax
    private String gstTaxName;

    // Optional: if creating new tax manually
    private Double taxPercent;
}
