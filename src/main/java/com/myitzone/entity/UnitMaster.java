package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UnitMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String unitName;
    private String gstUom;
    private String description;

    @ManyToOne
    @JoinColumn(name = "created_by_id")
    @JsonIgnoreProperties({"company", "roles", "password"})  // ignore heavy/lazy fields of User
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "admin_id")
    @JsonIgnoreProperties({"company", "roles", "password"})
    private CompanyAdmin createdByAdmin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Company company;

    @ManyToOne
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private AppModule module;

    private String subModuleName;
}
