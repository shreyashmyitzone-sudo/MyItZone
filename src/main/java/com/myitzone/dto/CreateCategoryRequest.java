package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCategoryRequest {
    private String mainModuleName;   // e.g., "Master"
    private String subModuleName;    // e.g., "Category Master"
    private String categoryName;     // e.g., "Electronics"
    private Long companyId;          // optional
}
