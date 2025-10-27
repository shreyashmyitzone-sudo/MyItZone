package com.myitzone.dto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class BranchResponse {
    private Long id;

    // Tab 1
    private String branchName;
    private String gstinNo;
    private String regUnder;
    private LocalDate wef;
    private String msme;
    private String msmeSize;
    private String panNumber;
    private String state;
    private String bankDetails;

    // Tab 2
    private String companyName;
    private String businessType;
    private String address;
    private String email;
    private String contactPerson;
    private String contactNumber;
    private String websiteAddress;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String prefix;
    private String digits;
    private String suffix;
}
