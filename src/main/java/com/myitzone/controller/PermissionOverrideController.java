package com.myitzone.controller;

import com.myitzone.Repository.CompanyAdminRepository;
import com.myitzone.Repository.UserRepository;
import com.myitzone.Repository.CompanyAdminRightsOverrideRepository;
import com.myitzone.Repository.UserRightsOverrideRepository;
import com.myitzone.Service.ServiceImpl.PermissionsService;
import com.myitzone.dto.CompanyAdminOverrideRequest;
import com.myitzone.dto.UserOverrideRequest;
import com.myitzone.entity.CompanyAdmin;
import com.myitzone.entity.CompanyAdminRightsOverride;
import com.myitzone.entity.User;
import com.myitzone.entity.UserRightsOverride;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/permissions/override")
@RequiredArgsConstructor
@Slf4j
public class PermissionOverrideController {

    private final CompanyAdminRepository companyAdminRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRightsOverrideRepository companyAdminRightsOverrideRepository;
    private final UserRightsOverrideRepository userRightsOverrideRepository;
    private final PermissionsService permissionsService;

    // ------------------ Add or Update Override for a Company Admin ------------------
    @PostMapping("/admin")
    public ResponseEntity<?> setCompanyAdminOverride(@RequestBody CompanyAdminOverrideRequest request) {

        CompanyAdmin admin = companyAdminRepository.findById(request.getAdminId())
                .orElseThrow(() -> new RuntimeException("Company Admin not found"));

        CompanyAdminRightsOverride override = companyAdminRightsOverrideRepository
                .findByCompanyAdminIdAndSubModuleName(request.getAdminId(), request.getSubModuleName())
                .orElse(new CompanyAdminRightsOverride());

        override.setCompanyAdmin(admin);
        override.setSubModuleName(request.getSubModuleName());
        override.setCanCreate(request.isCanCreate());
        override.setCanUpdate(request.isCanUpdate());
        override.setCanDelete(request.isCanDelete());
        override.setCanView(request.isCanView());

        companyAdminRightsOverrideRepository.save(override);

        log.info("Updated rights override for admin {} on submodule {}", admin.getUsername(), request.getSubModuleName());
        return ResponseEntity.ok("Override updated successfully for admin: " + admin.getUsername());
    }

    // ------------------ Add or Update Override for a User ------------------
    @PostMapping("/user")
    public ResponseEntity<?> setUserOverride(@RequestBody UserOverrideRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserRightsOverride override = userRightsOverrideRepository
                .findByUserIdAndSubModuleName(request.getUserId(), request.getSubModuleName())
                .orElse(new UserRightsOverride());

        override.setUser(user);
        override.setSubModuleName(request.getSubModuleName());
        override.setCanCreate(request.isCanCreate());
        override.setCanUpdate(request.isCanUpdate());
        override.setCanDelete(request.isCanDelete());
        override.setCanView(request.isCanView());

        userRightsOverrideRepository.save(override);

        log.info("Updated rights override for user {} on submodule {}", user.getUsername(), request.getSubModuleName());
        return ResponseEntity.ok("Override updated successfully for user: " + user.getUsername());
    }

    // ------------------ Remove Override for a Company Admin ------------------
    @DeleteMapping("/admin")
    public ResponseEntity<?> removeAdminOverride(@RequestBody CompanyAdminOverrideRequest request) {
        companyAdminRightsOverrideRepository.findByCompanyAdminIdAndSubModuleName(request.getAdminId(), request.getSubModuleName())
                .ifPresent(companyAdminRightsOverrideRepository::delete);
        return ResponseEntity.ok("Admin override removed successfully.");
    }

    // ------------------ Remove Override for a User ------------------
    @DeleteMapping("/user")
    public ResponseEntity<?> removeUserOverride(@RequestBody UserOverrideRequest request) {
        userRightsOverrideRepository.findByUserIdAndSubModuleName(request.getUserId(), request.getSubModuleName())
                .ifPresent(userRightsOverrideRepository::delete);
        return ResponseEntity.ok("User override removed successfully.");
    }


    // ------------------ User CRUD rights ------------------
    @PostMapping("/restrict-user-rights/{companyAdminId}")
    public ResponseEntity<String> restrictUserRights(
            @PathVariable Long companyAdminId,
            @RequestBody Map<String, Boolean> userRights) {

        permissionsService.restrictCompanyAdminUserRights(companyAdminId, userRights);
        return ResponseEntity.ok("User rights updated successfully");
    }
}
