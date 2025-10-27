package com.myitzone.dto;

import com.myitzone.entity.Role;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private Role role;
    private Long companyId;

    // Per-module permissions
    private List<ModulePermissionDto> modulePermissions = new ArrayList<>();

    private String companyName;


}