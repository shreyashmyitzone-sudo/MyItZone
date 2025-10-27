package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "user_module_permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserModulePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private AppModule module;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_submodule_permissions", joinColumns = @JoinColumn(name = "user_module_permission_id"))
    @MapKeyColumn(name = "submodule_name")
    private Map<String, SubModulePermissions> subModulePermissions = new HashMap<>();
    
    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private boolean canExport;
    private boolean canPrint;

    private boolean viewOwn;

    public String getModuleName() {
        return module != null ? module.getName() : null;
    }
}