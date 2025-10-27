package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "godown",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "module_id", "sub_module_name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Godown {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // 🔹 Link to Module
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private AppModule module;

    // 🔹 To identify from which submodule (e.g., "Godown Master")
    private String subModuleName;

    // 🔹 Who created it (User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private User createdBy;

    // 🔹 If created by Company Admin
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    @JsonIgnore
    private CompanyAdmin createdByAdmin;

    // 🔹 Company-level ownership
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    @JsonIgnore
    private Company company;
}