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
public class ManagePackageResponse {
    private String packageName;
    private List<ModuleInfo> modules;  // removed fullAccess

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModuleInfo {
        private String moduleName;
        private List<String> subModuleNames;
    }

    // Optional: convenience constructor without modules
    public ManagePackageResponse(String packageName) {
        this.packageName = packageName;
    }
}
