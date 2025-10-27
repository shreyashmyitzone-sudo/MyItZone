package com.myitzone.entity;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "branch_submodule_printing")
@Data
public class BranchSubmodulePrinting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    @JsonBackReference
    private Branch branch;

    private Long submoduleId;
    private String submoduleName;

    // snapshot of company autofilled fields
    private String companyName;
    private String typeOfBusiness;
    private String address;

    // ✅ Separate admin and user contacts
    private String adminEmail;
    private String adminContactNumber;
    private String userEmail;
    private String userContactNumber;

    private String contactPerson;
    private String websiteAddress;
    private LocalDate fromDate;
    private LocalDate toDate;

    // editable fields
    private String prefix;
    private String digits;
    private String suffix;
}
