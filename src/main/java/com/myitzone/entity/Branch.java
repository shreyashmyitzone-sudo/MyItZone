package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Tab 1 fields ---
    private String branchName;
    private String gstinNo;
    private String regUnder;
    private LocalDate wef;
    private String msme;
    private String msmeSize;
    private String panNumber;
    private String state;

    @Column(length = 1000)
    private String bankDetails;

    // ✅ New Fields
    private Boolean uniqueVoucher = false;
    private Boolean defaultBranch = false;

    // --- Tab 2 printing details ---
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "printing_details_id")
    private BranchPrintingDetails printingDetails;

    @ManyToOne
    @JoinColumn(name = "company_id")
    @JsonIgnore  // prevents serialization of the proxy object
    private Company company;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<BranchSubmodulePrinting> submodulePrintings = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "eway_details_id")
    @JsonManagedReference
    private EwayDetails ewayDetails;

    // ✅ Last Tab fields
    private String subjectJurisdiction = "Subject to Pune Jurisdiction Only";
    private String godownAddress;
    private String termsAndCondTitle = "TERMS & CONDITIONS :";
    @Column(length = 2000)
    private String termsData = "Payment to be made by Alc. Payee Cheque / NEFT Only. "
            + "Regen be charged on bill not paid within due date.\n"
            + "Cheque return charges 500 strictly.";

    // Tracks last generated invoice number for SalesInvoice
    private String lastSalesInvoiceNumber;
}