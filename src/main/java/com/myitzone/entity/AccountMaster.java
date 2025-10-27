package com.myitzone.entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "account_master")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccountMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tab 1: Main Info
    private String accountName;

    @ManyToOne
    private SubGroup subgroup;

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
    private String openingBalanceType; // DR / CR
    private Integer crDays;

    private String vendorCode;
    private boolean isTransporter;

    // Tab 2: Other Details
    private String accountCode;
    private String bankDetails; // single field
    private String addType; // billing / shipping / both
    private String website;
    private String description; // Desq
    private String referredBy;
    private String marketingExecutive;
    private String qrCodeExport; // QR code
    private String fax;
    private String remarks;

    private String email;       // A/c email
    private String phone1;
    private String phone2;
    private String phone3;
    private String phone4;


    // Relationships
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountContact> contacts = new ArrayList<>();


    @OneToOne(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private AccountSettings settings;

    @OneToOne(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private AccountGstDetails gstDetails;

    //--------------------------------------------------------//
    // 👉 Added single fields for Consignee and Site Address
    private List<String> consigneeAddresses;
    private String siteAddress;
}
