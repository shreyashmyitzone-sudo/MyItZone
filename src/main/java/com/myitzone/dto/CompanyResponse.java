package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {
    private Long id;
    private String name;
    private String address;
    private String urlSlug;
    private String createdBy;
    private boolean active;
    private String contact;

    // ✅ Reuse existing class
    private RepresentativePurchaseResponse representative;   // now using existing class
    private List<String> packageNames;    // Purchased/selected packages
    private List<String> subModuleNames;  // Selected submodules
}
