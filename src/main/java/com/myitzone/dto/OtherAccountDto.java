package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OtherAccountDto {
    private Long id;
    private String name;
    private Long groupId;
    private String groupName;
    private Long subGroupId;
    private String subGroupName;
    private String description;
}
