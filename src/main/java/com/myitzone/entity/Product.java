package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productName;

    @ManyToOne
    @JoinColumn(name = "unit_id")
    private UnitMaster unit;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "sub_category_id")
    private SubCategory subCategory;

    @Enumerated(EnumType.STRING)
    private ItemType productType;

    @ManyToOne
    @JoinColumn(name = "hsn_sac_id")
    private HSNCode hsnSacCode; // Assuming you already have HSN/SAC Master Entity

    private String hsnSacDescription;
    private Double taxPercentage;
    private String printDescription;

    private Double salesRate;
    private Double salesDiscount;
    private Double salesValueAfterDiscount;
    private Double afterTaxValue;

    private Double minSaleRate;
    private Double maxQuantity;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "created_by_admin_id")
    private CompanyAdmin createdByAdmin;

    @ManyToOne
    @JoinColumn(name = "module_id")
    private AppModule module;

    private String subModuleName;

    private Double conversionFactor;      // e.g., 1 for Piece, 10 for Box, 100 for Carton
    private Double quantityInBaseUnit;    // calculated as quantity * conversionFactor
}
