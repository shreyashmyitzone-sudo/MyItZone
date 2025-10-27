package com.myitzone.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GstTaxMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String taxName;

    private Double taxPercent;

    private String groupUnder; // dropdown from Group Master

    @Column(length = 1000)
    private String printDescription;

    @Enumerated(EnumType.STRING)
    private StateCentralTax stateCentralTax;

    @Enumerated(EnumType.STRING)
    private OnValue onValue;

    @ManyToOne
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "admin_id")
    private CompanyAdmin createdByAdmin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne
    private AppModule module;

    private String subModuleName;

    @ManyToOne
    @JoinColumn(name = "tax_type_id")
    private TaxTypeMaster taxType;   // keep only this
}
