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
public class SubModuleBatchRequest {
    private String parentModuleName;       // Main module
    private List<String> subModuleNames;   // Multiple submodules to add
}
