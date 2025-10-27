package com.myitzone.dto;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubmoduleInfoDTO {
    private Long submoduleId;
    private String submoduleName;
    private String packageName;
    private String moduleName;

    // autofilled company fields
    private String companyName;
    private String typeOfBusiness;
    private String address;
    private String email;
    private String contactPerson;
    private String contactNumber;
    private String websiteAddress;
    private LocalDate fromDate;
    private LocalDate toDate;

    // editable
    private String prefix;
    private String digits;
    private String suffix;
}
