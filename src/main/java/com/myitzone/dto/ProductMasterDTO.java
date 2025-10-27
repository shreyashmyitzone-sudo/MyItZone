package com.myitzone.dto;

import lombok.Data;

@Data
public class ProductMasterDTO {
    private Long id;
    private String productName;

    // Unit info
    private Long unitId;          // optional, still keep ID if needed
    private String unitName;      // for dropdown display

    // Category info
    private Long categoryId;
    private String categoryName;

    // SubCategory info
    private Long subCategoryId;
    private String subCategoryName;

    private String productType;
    private String hsnSacCode;
    private String hsnSacDescription;
    private Double taxPercent;
    private String printDescription;
    private Double salesRate;
    private Double salesDiscount;
    private Double salesValueAfterDiscount;
    private Double afterTaxValue;
    private Double minSaleRate;
    private Double maxQuantity;
    private Long companyId;

    // NEW FIELDS
    private Double conversionFactor;    // Conversion factor for the unit
    private Double quantityInBaseUnit;  // Quantity in base unit
}
