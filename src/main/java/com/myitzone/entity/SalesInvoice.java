package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SalesInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch branch;

    private String invoiceNumber;
    private LocalDate invoiceDate;

    @ManyToOne
    @JoinColumn(name = "buyer_id")
    private AccountMaster buyer;

    @ManyToOne
    @JoinColumn(name = "consignee_id")
    private AccountMaster consignee;

    private String referenceNumber;
    private String paymentTerms;

    // 🚀 Newly added fields
    private String challanNo;
    private LocalDate challanDate;
    private String orderNo;
    private LocalDate orderDate;
    private String vehicleNumber;
    private String dispatchThrough;
    private String kindAttention;
    private Integer creditDays;
    private String siteAddress;
    private Double amountBeforeTax;
    private Double taxAmount;

    @OneToMany(mappedBy = "salesInvoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<SalesInvoiceItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "salesInvoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SalesInvoiceOtherCharge> otherCharges = new ArrayList<>();

    private Double totalAmount;
}