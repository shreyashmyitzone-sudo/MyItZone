package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "purchasedPackages", "representatives", "enquiries"})
    private Company company;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<UserModulePermission> modulePermissions = new ArrayList<>();

    // Permission fields (optional global flags)
    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private boolean canExport;
    private boolean canPrint;

    // Helper methods for bidirectional relations
    public void addModulePermission(UserModulePermission permission) {
        modulePermissions.add(permission);
        permission.setUser(this);
    }

    public void removeModulePermission(UserModulePermission permission) {
        modulePermissions.remove(permission);
        permission.setUser(null);
    }

    public void clearModulePermissions() {
        for (UserModulePermission permission : new ArrayList<>(modulePermissions)) {
            removeModulePermission(permission);
        }
    }

    // JSON map for user rights
    @Column(columnDefinition = "json")
    @Convert(converter = com.myitzone.config.JsonMapConverter.class)
    private Map<String, Map<String, Map<String, Boolean>>> currentUserRestrictions;

}
