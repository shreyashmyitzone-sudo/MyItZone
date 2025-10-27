package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModulePermissionDto {

    private String mainModuleName;         // Parent module name
    private List<String> subModuleNames;   // List of submodule names (for quick reference)

    private List<SubModulePermissionDto> subModules = new ArrayList<>();  // Detailed submodule permissions

    private boolean canCreate;     // Permission for creating in the main module
    private boolean canUpdate;     // Permission for updating in the main module
    private boolean canDelete;     // Permission for deleting in the main module
    private boolean canView;       // Permission for viewing in the main module
    private boolean canExport;     // Permission for exporting in the main module
    private boolean canPrint;      // Permission for printing in the main module
    private boolean viewOwn;       // If true, user can view only their own data

}
