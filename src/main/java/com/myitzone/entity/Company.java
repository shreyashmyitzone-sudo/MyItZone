package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Date fromDate;
    private Date toDate;
    private String address;
    private String adminUsername;
    private String contactPerson;
    private String typeOfBusiness;
    private String mobileNumber;
    private String email;
    private String username;
    private String password;
    private String createdBy;

    @Column(unique = true, nullable = false)
    private String urlSlug;

    private String companyCode;
    private boolean active;

    @Column(name = "payment_status", nullable = false)
    private String paymentStatus = "PENDING";  // default value

    private String status;

    // ⚡ Ignore these on serialization to prevent infinite recursion
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<CompanyRepresentative> representatives = new ArrayList<>();

//    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//    @JsonIgnore
//    private List<CompanyPurchasedPackage> purchasedPackages = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String selectedPackagesJson;

    @OneToMany(mappedBy = "company", fetch = FetchType.EAGER)
    @JsonIgnore
    private List<Enquiry> enquiries = new ArrayList<>();
}
