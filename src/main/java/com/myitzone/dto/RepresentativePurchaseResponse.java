package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepresentativePurchaseResponse {

    private Long repId;
    private String repUsername;
    private List<String> packageNames;
    private List<String> subModuleNames;
}
