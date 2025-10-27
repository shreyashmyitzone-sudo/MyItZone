package com.myitzone.dto;

public record UpdateProductRequest(
        Long productId,
        String productName,
        Long unitId,
        Long categoryId,
        Long subCategoryId,
        String productType,
        Long hsnCodeId,           // optional HSN/SAC selection
        String printDescription,  // optional override
        Double salesRate,
        Double salesDiscount,
        Double minSaleRate,
        Double maxQuantity
) {}
