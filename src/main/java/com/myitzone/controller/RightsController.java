package com.myitzone.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myitzone.Repository.CompanyAdminRepository;
import com.myitzone.Repository.SuperAdminTwoRepository;
import com.myitzone.Service.ServiceImpl.RightService;
import com.myitzone.Service.ServiceImpl.SuperAdminTwoServiceImpl;
import com.myitzone.entity.CompanyAdmin;
import com.myitzone.entity.SuperAdminTwo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
@Slf4j
@RestController
@RequiredArgsConstructor
public class RightsController {

    private final SuperAdminTwoServiceImpl superAdminTwoService;
    private final RightService rightService;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final ObjectMapper objectMapper; // ✅ Spring will inject it

//    @PutMapping("/company-admins/rights")
//    public ResponseEntity<String> updateCompanyAdminRights(
//            @RequestBody Map<String, Map<String, Boolean>> rights) { // multiple actions per module
//        superAdminTwoService.restrictCompanyAdminRights(rights);
//        return ResponseEntity.ok("Company admin rights updated successfully");
//    }


    @PostMapping("/restrict-company-admin/{companySlug}")
    public ResponseEntity<?> updateCompanyAdminRestrictions(
            @PathVariable String companySlug,
            @RequestBody Map<String, Map<String, Boolean>> restrictions,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            SuperAdminTwo sa2 = superAdminTwoRepository.findByAssignedCompanySlug(companySlug)
                    .orElseThrow(() -> new RuntimeException("No SA2 assigned for company: " + companySlug));

            // Transform into nested map <Module, <SubModule, <Action, Boolean>>>
            Map<String, Map<String, Map<String, Boolean>>> nestedRestrictions = new HashMap<>();
            restrictions.forEach((subModule, actions) -> {
                Map<String, Map<String, Boolean>> subModuleMap = new HashMap<>();
                subModuleMap.put(subModule, actions); // wrap actions in submodule map
                nestedRestrictions.put(subModule, subModuleMap); // use submodule as module key
            });

            sa2.setCurrentUserRestrictions(nestedRestrictions);

            superAdminTwoRepository.save(sa2);

            return ResponseEntity.ok("Company Admin restrictions updated successfully.");
        } catch (Exception e) {
            log.error("Failed to update company admin restrictions", e);
            return ResponseEntity.badRequest().body("Error updating restrictions: " + e.getMessage());
        }
    }


    // ------------------ User CRUD rights ------------------
// ------------------ User CRUD rights ------------------
    @PutMapping("/restrict-user-rights")
    public ResponseEntity<String> restrictUserRights(
            @RequestParam String companySlug,   // use company slug instead of admin ID
            @RequestBody Map<String, Boolean> userRights) {

        // Fetch the single admin of the company
        CompanyAdmin admin = companyAdminRepository.findFirstByCompany_UrlSlug(companySlug)
                .orElseThrow(() -> new RuntimeException("Company admin not found for company: " + companySlug));

        // Update rights
        rightService.restrictCompanyAdminUserRights(admin.getId(), userRights);

        return ResponseEntity.ok("User rights updated successfully");
    }
}
