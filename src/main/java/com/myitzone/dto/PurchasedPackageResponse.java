package com.myitzone.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchasedPackageResponse {

    private String packageName;
    private List<String> parentModuleNames; // for modules
    private List<String> subModuleNames;    // for submodules
}
