package com.myitzone.dto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemResponse {
    private Long id;
    private String name;
    private String description;
    private String moduleName;
    private String subModuleName;
    private UserDto createdBy;
}