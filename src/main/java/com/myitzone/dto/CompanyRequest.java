package com.myitzone.dto;
import lombok.Data;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class CompanyRequest {
    private String name;
    private Date fromDate;           // Start of financial year
    private Date toDate;             // End of financial year
    private String address;
    private String typeOfBusiness;
    private String contactPerson;
    private String mobileNumber;
    private String email;
    private String username;         // Admin username
    private String password;         // Admin password
    private List<String> selectedPackageNames; // Optional: selected packages
    private Long enquiryId;


    //--------//

    private String status;
    private String paymentStatus;
}
