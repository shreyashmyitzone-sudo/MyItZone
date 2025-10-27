package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompanyAdminOverrideRequest {
    private Long adminId;
    private String subModuleName;
    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
}
