package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class BranchPrintingDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String typeOfBusiness;
    private String address;

    // ✅ Separate admin and user contacts
    private String adminEmail;
    private String adminContactNumber;
    private String userEmail;
    private String userContactNumber;

    private String contactPerson; // could be admin's name
    private String websiteAddress;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String prefix;
    private String digits;
    private String suffix;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    @JsonIgnore
    private Branch branch;

    @ManyToOne
    @JoinColumn(name = "submodule_id")
    private SubModule subModule;


}
