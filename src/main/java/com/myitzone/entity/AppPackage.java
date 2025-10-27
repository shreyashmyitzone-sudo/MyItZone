package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;   // Package name
    private Double price;

    // ✅ All modules included in this package
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "package_module",
            joinColumns = @JoinColumn(name = "package_id"),
            inverseJoinColumns = @JoinColumn(name = "module_id")
    )
    private List<AppModule> modules;

    // ✅ If not fullAccess, then restrict to only selected submodules
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "package_submodule",
            joinColumns = @JoinColumn(name = "package_id"),
            inverseJoinColumns = @JoinColumn(name = "submodule_id")
    )
    private List<SubModule> allowedSubModules;
}