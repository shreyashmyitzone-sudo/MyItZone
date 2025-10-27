package com.myitzone.dto;

public record CreateProductRequest(
        String mainModuleName,
        String subModuleName,
        String productName,
        Long unitId,
        Long categoryId,
        Long subCategoryId,
        String productType,
        Long hsnCodeId,           // optional HSN/SAC selection
        String printDescription,  // optional, defaults to product name
        Double salesRate,
        Double salesDiscount,
        Double minSaleRate,       // optional
        Double maxQuantity        // optional
) {}