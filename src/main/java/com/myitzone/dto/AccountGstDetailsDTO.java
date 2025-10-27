package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountGstDetailsDTO {
    private Long id;
    private Long gstTypeId;
    private String gstTypeName;
    private String arnNumber;
    private LocalDate effectiveFrom;
    private String itPanNo;
}
