package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GstTaxMasterDTO {
    private Long id;
    private String taxName;
    private String taxType;
    private Double taxPercent;
    private String stateCentralTax;
    private String groupUnder;
    private String printDescription;
    private String onValue;
}
