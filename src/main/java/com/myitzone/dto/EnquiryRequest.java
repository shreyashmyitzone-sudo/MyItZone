package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnquiryRequest {
    private Long representativeId;
    private String companyName;
    private List<PurchaseItem> purchases;   // NEW

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseItem {
        private String packageName;
        private String parentModuleName;
        private List<String> subModuleNames; // empty = full module
    }
}