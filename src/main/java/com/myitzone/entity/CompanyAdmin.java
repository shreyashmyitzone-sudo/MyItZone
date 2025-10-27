package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "company_admins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyAdmin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;  // must be COMPANY_ADMIN

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private boolean active = true;

    @Column(name = "can_create_users", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private boolean canCreateUsers = true;

    @Column(name = "can_update_users", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private boolean canUpdateUsers = true;

    @Column(name = "can_delete_users", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canDeleteUsers = false;

    @Column(name = "can_view_users", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private boolean canViewUsers = true;

    @Column(name = "can_export_users", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canExportUsers = false;

    @Column(name = "can_print_users", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canPrintUsers = false;

    @Column(name = "has_full_rights", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean hasFullRights = false;

}
