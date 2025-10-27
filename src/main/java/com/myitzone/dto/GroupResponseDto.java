package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GroupResponseDto {
    private Long id;
    private String name;
    private String moduleName;
}
