package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryResponseDto {
    private Long id;
    private String mainModuleName; // <-- new
    private String subModuleName;
    private String name;
    private List<String> subCategoryNames;
}