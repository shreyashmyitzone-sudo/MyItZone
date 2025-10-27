package com.myitzone.entity;

import com.myitzone.config.JsonMapConverter;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuperAdminTwo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;

    // Current selected company (for login context)
    private String currentCompanySlug;

    // Assigned companies (all companies this SA2 can access)
    @ElementCollection
    private List<String> assignedCompanies = new ArrayList<>();

    @Column(columnDefinition = "json")
    @Convert(converter = JsonMapConverter.class) // custom converter
    private Map<String, Map<String, Map<String, Boolean>>> currentUserRestrictions;
}
