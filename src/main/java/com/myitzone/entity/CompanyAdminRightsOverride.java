package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "company_admin_rights_override")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyAdminRightsOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "company_admin_id", nullable = false)
    private CompanyAdmin companyAdmin;

    @Column(name = "sub_module_name", nullable = false)
    private String subModuleName;

    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
}
