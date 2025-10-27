package com.myitzone.dto;
import com.myitzone.entity.AccountContact;
import com.myitzone.entity.AccountSettings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountMasterDto {
    private Long id;
    private String accountName;
    private Long subgroupId;
    private String subgroupName;
    private String msmeNumber;
    private String gstNumber;
    private boolean registered;
    private String addressLine1;
    private String addressLine2;
    private String addressLine3;
    private String fullAddress;
    private String area;
    private String city;
    private String stateName;
    private String pincode;
    private String country;
    private Double distanceKm;
    private Double openingBalance;
    private String openingBalanceType;
    private Integer crDays;
    private String vendorCode;
    private String accountCode;
    private String bankDetails;
    private String addType;
    private String website;
    private String description;
    private String referredBy;
    private String marketingExecutive;
    private String qrCodeExport;
    private String fax;
    private String remarks;
    private String email;
    private String phone1;
    private String phone2;
    private String phone3;
    private String phone4;

    private List<AccountContact> contacts;
    private AccountSettings settings;
    private AccountGstDetailsDTO gstDetails;

    //---------------------------------------------//
    private List<String> consigneeAddresses;
    private String siteAddress;
}
