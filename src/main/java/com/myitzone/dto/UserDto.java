package com.myitzone.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    private Long id;
    private String username;
    private String role;
    private CompanyDto company;
    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private boolean canExport;
    private boolean canPrint;
}