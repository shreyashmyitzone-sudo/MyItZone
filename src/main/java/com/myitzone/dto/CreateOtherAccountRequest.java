package com.myitzone.dto;
import lombok.Data;

@Data
public class CreateOtherAccountRequest {
    private String name;
    private Long groupId;
    private Long subGroupId;
    private String description;
    private Long companyId; // optional for permission checks
}
