package com.myitzone.dto;

import lombok.Data;

// DTO: CreateGodownRequest.java
@Data
public class CreateGodownRequest {
    private String godownName;
    private Long companyId; // nullable
}
