package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hsn_code")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HSNCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hsn_code", nullable = false, unique = true)
    private Long hsnCode;

    @Column(name = "tax_percent")
    private Double taxPercent;

    @Column(name = "item_type")
    @Enumerated(EnumType.STRING)
    private ItemType itemType; //GOODS and SERVICES

    @Column(columnDefinition = "TEXT")
    private String description;

    // Audit fields
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_admin")
    private CompanyAdmin createdByAdmin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gst_tax_id")
    private GstTaxMaster gstTax; // reference to GST tax
}