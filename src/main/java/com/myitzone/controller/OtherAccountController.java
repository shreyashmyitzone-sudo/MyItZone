package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.OtherAccountServiceImpl;
import com.myitzone.dto.CreateOtherAccountRequest;
import com.myitzone.dto.OtherAccountDto;
import com.myitzone.dto.UpdateOtherAccountRequest;
import com.myitzone.entity.OtherAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/other-accounts")
@RequiredArgsConstructor
public class OtherAccountController {

    private final OtherAccountServiceImpl otherAccountService;

    // ---------------- CREATE ----------------
    @PostMapping("/create")
    public ResponseEntity<?> createOtherAccount(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestBody CreateOtherAccountRequest request) {

        String username = principal.getUsername();

        try {
            OtherAccount created = otherAccountService.createOtherAccount(
                    username,
                    request.getName(),
                    request.getGroupId(),
                    request.getSubGroupId(),
                    request.getDescription(),
                    request.getCompanyId()
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Other Account created successfully",
                    "account", otherAccountService.mapToDto(created)
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    // ---------------- UPDATE ----------------
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateOtherAccount(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long id,
            @RequestBody UpdateOtherAccountRequest request) {

        String username = principal.getUsername();

        try {
            OtherAccount updated = otherAccountService.updateOtherAccount(
                    username,
                    id,
                    request.getName(),
                    request.getGroupId(),
                    request.getSubGroupId(),
                    request.getDescription(),
                    request.getCompanyId()
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Other Account updated successfully",
                    "account", otherAccountService.mapToDto(updated)
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    // ---------------- DELETE ----------------
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteOtherAccount(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId) {

        String username = principal.getUsername();

        try {
            otherAccountService.deleteOtherAccount(username, id, companyId);
            return ResponseEntity.ok(Map.of("message", "Other Account deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    // ---------------- GET ALL ----------------
    @GetMapping("/all")
    public ResponseEntity<?> getAllOtherAccounts(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam(required = false) Long companyId) {

        String username = principal.getUsername();

        try {
            List<OtherAccountDto> accounts = otherAccountService.getAllOtherAccounts(username, companyId);
            return ResponseEntity.ok(Map.of(
                    "content", accounts,
                    "totalItems", accounts.size()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }
}
