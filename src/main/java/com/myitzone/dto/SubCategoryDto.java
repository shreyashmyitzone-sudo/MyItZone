package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubCategoryDto {
    private Long userId;          // ID of the user performing action
    private String moduleName;    // Module name for permission check
    private String name;          // SubCategory name
    private Long categoryId;
}
