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
public class UserRequest {
    private String username;
    private String password;
    private Role role;
    private Long companyId;
    private List<ModulePermissionDto> modulePermissions = new ArrayList<>();
}
