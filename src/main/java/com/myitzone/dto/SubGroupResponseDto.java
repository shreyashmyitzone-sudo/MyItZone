package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubGroupResponseDto {
    private Long id;
    private String name;
    private Long groupId;
    private String groupName;
}
