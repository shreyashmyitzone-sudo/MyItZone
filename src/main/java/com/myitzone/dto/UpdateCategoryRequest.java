package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCategoryRequest {
    private String mainModuleName;
    private String subModuleName;
    private String categoryName;
    private Long companyId;          // add this field for passing company context
}
