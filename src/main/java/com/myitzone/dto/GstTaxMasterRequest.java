package com.myitzone.dto;

import lombok.Data;

@Data
public class GstTaxMasterRequest {
    private String mainModule;
    private String subModule;
    private String taxName;

    private Long taxTypeId;       // ID of TaxTypeMaster
    private Double taxPercent;
    private String stateCentralTax; // SGST / CGST / IGST
    private String groupUnder;      // dropdown from Group Master
    private String printDescription;
    private String onValue;         // BEFORE_GST / AFTER_GST / CUMULATIVE / GROSS
}
