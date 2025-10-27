package com.myitzone.dto;

import lombok.Data;

@Data
public class UpdateGodownRequest {
    private String godownName;
    private Long companyId; // nullable
}