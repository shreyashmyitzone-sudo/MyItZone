package com.myitzone.dto;

import com.myitzone.entity.AppModule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAdminModuleResponse {
    private String companyName;
    private List<AppModule> modules; // Can also be List<String> for module names
}
