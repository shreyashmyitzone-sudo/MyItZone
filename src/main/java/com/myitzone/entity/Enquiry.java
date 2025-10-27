package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Enquiry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;

    @ManyToOne
    @JoinColumn(name = "company_id") // links to Company table
    private Company company;

    @ManyToOne
    private CompanyRepresentative representative;

    @ManyToMany
    @JoinTable(
            name = "enquiry_selected_packages",
            joinColumns = @JoinColumn(name = "enquiry_id"),
            inverseJoinColumns = @JoinColumn(name = "package_id")
    )
    private List<AppPackage> selectedPackages = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "enquiry_selected_submodules",
            joinColumns = @JoinColumn(name = "enquiry_id"),
            inverseJoinColumns = @JoinColumn(name = "submodule_id")
    )
    private List<SubModule> selectedSubModules = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();


    private boolean isPurchase = false;

    @Enumerated(EnumType.STRING)
    private EnquiryStatus status = EnquiryStatus.PENDING;
}