package com.myitzone.dto;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CompanyAdminResponse {
    private Long id;
    private String username;
    private String email;
    private Long companyId;
    private String companyName;
    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private String companySlug;
}
