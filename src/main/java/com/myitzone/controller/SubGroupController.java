package com.myitzone.controller;

import com.myitzone.Repository.GroupRepository;
import com.myitzone.Service.ServiceImpl.PermissionsService;
import com.myitzone.Service.ServiceImpl.SubGroupServiceImpl;
import com.myitzone.dto.ApiResponse;
import com.myitzone.dto.CreateSubGroupRequest;
import com.myitzone.entity.AppGroup;
import com.myitzone.entity.SubGroup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/subgroups")
@RequiredArgsConstructor
public class SubGroupController {

    private final SubGroupServiceImpl subGroupService;
    private final GroupRepository groupRepository;
    private final PermissionsService permissionsService;

    public record UpdateSubGroupRequest(String subGroupName) {}

    // ---------------- CREATE ----------------
    @PostMapping("/create/{groupId}")
    public ResponseEntity<String> createSubGroup(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long groupId,
            @RequestBody CreateSubGroupRequest request) {

        ApiResponse<SubGroup> response = subGroupService.createSubGroup(
                principal.getUsername(),
                groupId,
                request.moduleName(),
                request.subGroupName()
        );

        if (!response.isSuccess()) {
            return ResponseEntity.badRequest().body(response.getMessage());
        }

        return ResponseEntity.ok(response.getMessage());
    }

    // ---------------- GET ALL ----------------
    @GetMapping("/all/{groupId}")
    public ResponseEntity<?> getSubGroups(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        String username = principal.getUsername();

        AppGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        String moduleName = group.getModule() != null ? group.getModule().getName() : null;

        // ✅ Permission check using updated service
        boolean canView = permissionsService.hasPermission(
                username,
                null,
                "Accounts SubGroup Master",
                PermissionsService.Action.VIEW
        );

        if (!canView) {
            return ResponseEntity.status(403)
                    .body(Map.of(
                            "status", 403,
                            "error", "Forbidden",
                            "message", "You do not have permission to view subgroups"
                    ));
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<SubGroup> subGroupsPage = subGroupService.getSubGroups(groupId, pageable, search);

        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", "SubGroups fetched successfully",
                "data", subGroupsPage
        ));
    }

    // ---------------- UPDATE ----------------
    @PutMapping("/update/{subGroupId}")
    public ResponseEntity<String> updateSubGroup(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long subGroupId,
            @RequestBody UpdateSubGroupRequest request) {

        try {
            subGroupService.updateSubGroup(principal.getUsername(), subGroupId, request.subGroupName());
            return ResponseEntity.ok("SubGroup updated successfully");
        } catch (RuntimeException ex) {
            return ResponseEntity.status(403).body(ex.getMessage());
        }
    }

    // ---------------- DELETE ----------------
    @DeleteMapping("/delete/{subGroupId}")
    public ResponseEntity<String> deleteSubGroup(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long subGroupId) {

        try {
            subGroupService.deleteSubGroup(principal.getUsername(), subGroupId);
            return ResponseEntity.ok("SubGroup deleted successfully");
        } catch (RuntimeException ex) {
            String msg = ex.getMessage();
            if (msg != null && msg.contains("permission")) {
                return ResponseEntity.status(403).body(msg);
            } else if (msg != null && msg.contains("not found")) {
                return ResponseEntity.status(404).body(msg);
            } else {
                return ResponseEntity.status(500).body("Something went wrong");
            }
        }
    }
}