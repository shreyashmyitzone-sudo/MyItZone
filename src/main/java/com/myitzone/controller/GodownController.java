package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.GodownServiceImpl;
import com.myitzone.dto.CreateGodownRequest;
import com.myitzone.dto.UpdateGodownRequest;
import com.myitzone.entity.Godown;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/godowns")
@RequiredArgsConstructor
@Slf4j
public class GodownController {

    private final GodownServiceImpl godownService;

    // ---------------- CREATE GODOWN ----------------
    @PostMapping("/create")
    public ResponseEntity<String> createGodown(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestBody CreateGodownRequest request) {

        String username = principal.getUsername();
        String godownName = request.getGodownName().trim();
        Long companyId = request.getCompanyId();

        try {
            Godown created = godownService.createGodown(username, godownName, companyId);
            return ResponseEntity.ok("Godown created successfully: " + created.getName());
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("already exists")) {
                return ResponseEntity.status(409).body(msg);
            }
            return ResponseEntity.status(400).body(msg);
        }
    }

    // ---------------- UPDATE GODOWN ----------------
    @PutMapping("/update/{godownId}")
    public ResponseEntity<String> updateGodown(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long godownId,
            @RequestBody UpdateGodownRequest request) {

        String username = principal.getUsername();
        Long companyId = request.getCompanyId();

        try {
            Godown updated = godownService.updateGodown(username, godownId, request.getGodownName().trim(), companyId);
            return ResponseEntity.ok("Godown updated successfully: " + updated.getName());
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    // ---------------- DELETE GODOWN ----------------
    @DeleteMapping("/delete/{godownId}")
    public ResponseEntity<String> deleteGodown(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long godownId,
            @RequestParam(required = false) Long companyId) {

        String username = principal.getUsername();

        try {
            godownService.deleteGodown(username, godownId, companyId);
            return ResponseEntity.ok("Godown deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    // ---------------- GET ALL GODOWNS ----------------
    @GetMapping("/all")
    public ResponseEntity<?> getAllGodowns(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam(required = false) Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Godown> godowns = godownService.getAllGodowns(principal.getUsername(), companyId, pageable);
            return ResponseEntity.ok(godowns);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }
}
