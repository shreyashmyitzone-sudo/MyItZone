package com.myitzone.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionSet {
    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private boolean canView;
    private boolean canExport;
    private boolean canPrint;
    private boolean viewOwn;
}
