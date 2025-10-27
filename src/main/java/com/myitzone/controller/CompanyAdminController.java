package com.myitzone.controller;

import com.myitzone.Repository.CompanyAdminRepository;
import com.myitzone.Service.AppService;
import com.myitzone.Service.CompanyAdminService;
import com.myitzone.Service.CompanyService;
import com.myitzone.Service.ServiceImpl.PermissionsService;
import com.myitzone.dto.*;
import com.myitzone.entity.CompanyAdmin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/company-admin")
@RequiredArgsConstructor
public class CompanyAdminController {

    private final CompanyAdminService companyAdminService;
    private final CompanyAdminRepository companyAdminRepository;
    private final AppService appService;
    private final CompanyService companyService;

    // ---------------- CREATE USER ----------------
    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody UserRequest dto,
                                        Authentication authentication) {
        String adminUsername = authentication.getName();
        CompanyAdmin admin = companyAdminRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!admin.isHasFullRights() && !admin.isCanCreateUsers()) {
            return ResponseEntity.status(403)
                    .body("You do not have permission to create users");
        }

        UserResponse response = companyAdminService.createUser(adminUsername, dto);
        return ResponseEntity.ok(response);
    }

    // ---------------- LIST USERS ----------------
    @GetMapping("/users")
    public ResponseEntity<?> listUsers(Authentication authentication,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size) {
        String adminUsername = authentication.getName();
        CompanyAdmin admin = companyAdminRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!admin.isHasFullRights() && !admin.isCanViewUsers()) {
            return ResponseEntity.status(403)
                    .body("You do not have permission to view users");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<UserResponse> usersPage = companyAdminService.listUsers(adminUsername, pageable);
        return ResponseEntity.ok(usersPage);
    }

    // ---------------- UPDATE USER ----------------
    @PutMapping("/users/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Long userId,
                                        @RequestBody UserRequest dto,
                                        Authentication authentication) {
        String adminUsername = authentication.getName();
        CompanyAdmin admin = companyAdminRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (admin.getCompany() == null) {
            return ResponseEntity.status(403).body("Admin does not belong to any company");
        }

        if (!admin.isHasFullRights() && !admin.isCanUpdateUsers()) {
            return ResponseEntity.status(403)
                    .body("You do not have permission to update users");
        }

        UserResponse response = companyAdminService.updateUser(adminUsername, userId, dto);
        return ResponseEntity.ok(response);
    }
    // ---------------- DELETE USER ----------------
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId,
                                        Authentication authentication) {
        String adminUsername = authentication.getName();
        CompanyAdmin admin = companyAdminRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!admin.isHasFullRights() && !admin.isCanDeleteUsers()) {
            return ResponseEntity.status(403)
                    .body("You do not have permission to delete users");
        }

        companyAdminService.deleteUser(adminUsername, userId);
        return ResponseEntity.ok("User deleted successfully");
    }

    // ---------------- GET COMPANY ADMIN RIGHTS ----------------
    @GetMapping("/{adminId}/rights")
    public ResponseEntity<?> getCompanyAdminRights(@PathVariable Long adminId) {
        return ResponseEntity.ok(companyAdminService.getCompanyAdminRights(adminId));
    }

    @GetMapping
    public ResponseEntity<List<CompanyAdminResponse>> getAllCompanyAdmins() {
        return ResponseEntity.ok(companyAdminService.getAllCompanyAdmins());
    }
}