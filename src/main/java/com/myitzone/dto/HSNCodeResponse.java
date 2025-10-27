package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HSNCodeResponse {
    private Long id;
    private Long hsnCode;
    private int taxPercent;
    private String itemType;
    private String description;
}
