package com.myitzone.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "company_representatives")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyRepresentative {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Company Details
    private String companyName;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String address;
    private String typeOfBusiness;

    // Contact Person Details
    private String contactPerson;
    private String contactNumber;
    private String email;

    // Login Credentials
    private String username;
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    // 📌 Add this for storing purchased packages
    @ManyToMany
    @JoinTable(
            name = "representative_packages",
            joinColumns = @JoinColumn(name = "representative_id"),
            inverseJoinColumns = @JoinColumn(name = "package_id")
    )
    private List<AppPackage> selectedPackages; // ✅ This enables get/set
}
