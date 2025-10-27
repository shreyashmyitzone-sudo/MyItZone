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
public class PackagesInfoResponse {
    private String packageName;
    private boolean fullAccess;
    private List<ModuleInfo> modules;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModuleInfo {
        private String moduleName;
        private List<String> subModuleNames;
    }
}
