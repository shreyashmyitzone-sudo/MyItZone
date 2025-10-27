package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "category",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "module_id", "sub_module_name"}))
@Getter
@Setter
@NoArgsConstructor   // ✅ Required by JPA
@AllArgsConstructor
@Builder
public class Category {
    @Id
    @GeneratedValue
    private Long id;
    private String name;

    @ManyToOne
    private User createdBy;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    private List<SubCategory> subCategories;

    @ManyToOne
    private AppModule module;

    @ManyToOne
    @JoinColumn(name = "admin_id")  // Add this column
    private CompanyAdmin createdByAdmin;

    private String subModuleName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
}