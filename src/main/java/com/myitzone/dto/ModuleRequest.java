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
public class ModuleRequest {
    private String mainModuleName;           // For creating a main module
    private String parentModuleName;         // Parent module name for submodules
    private List<String> subModuleNames;     // List of submodules (single or bulk)
}
