package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmodulePrintingResponseDTO {
    private Long submoduleId;
    private String submoduleName;

    // Editable fields
    private String prefix;
    private String digits;
    private String suffix;

    // Auto-filled (read-only in frontend)
    private String companyName;
    private String typeOfBusiness;
    private String address;
    private String email;
    private String contactPerson;
    private String contactNumber;
    private String websiteAddress;
    private LocalDate fromDate;
    private LocalDate toDate;

    private String adminEmail;
    private String userEmail;
    private String adminContactNumber;
    private String userContactNumber;
}
