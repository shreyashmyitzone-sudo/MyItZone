package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UnitMasterDTO {
    private Long id;
    private String unitName;
    private String gstUom;
    private String description;
}
