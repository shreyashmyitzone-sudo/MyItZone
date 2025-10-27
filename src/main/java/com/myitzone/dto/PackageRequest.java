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
public class PackageRequest {
    private String name;

    // Change primitive double to wrapper Double to allow null
    private Double price;

    // Optional parent module name
    private String parentModuleName;

    // Either list of submodule names OR full module names
    private List<String> subModuleNames;
    private List<String> fullModuleNames;
}
