package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.GroupServiceImpl;
import com.myitzone.Service.ServiceImpl.PermissionsService;
import com.myitzone.dto.GroupResponseDto;
import com.myitzone.entity.AppGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupServiceImpl groupService;
    private final PermissionsService permissionsService;

    public record CreateGroupRequest(String groupName) {}
    public record UpdateGroupRequest(String groupName) {}

    private static final String SUBMODULE_NAME = "Accounts Group Master";

    // ---------------- CREATE GROUP ----------------
    @PostMapping("/create")
    public ResponseEntity<?> createGroup(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestBody CreateGroupRequest request) {

        String username = principal.getUsername();

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.CREATE)) {
            return ResponseEntity.status(403).body("You do not have permission to create a group.");
        }

        AppGroup createdGroup = groupService.createGroup(username, null, SUBMODULE_NAME, request.groupName());
        return ResponseEntity.ok(Map.of(
                "message", "Group created successfully",
                "groupName", createdGroup.getName()
        ));
    }

    // ---------------- UPDATE GROUP ----------------
    @PutMapping("/update/{groupId}")
    public ResponseEntity<?> updateGroup(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long groupId,
            @RequestBody UpdateGroupRequest request) {

        String username = principal.getUsername();

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.UPDATE)) {
            return ResponseEntity.status(403).body("You do not have permission to update this group.");
        }

        AppGroup updatedGroup = groupService.updateGroup(username, groupId, request.groupName());
        return ResponseEntity.ok(Map.of(
                "message", "Group updated successfully",
                "groupName", updatedGroup.getName()
        ));
    }

    // ---------------- DELETE GROUP ----------------
    @DeleteMapping("/delete/{groupId}")
    public ResponseEntity<?> deleteGroup(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long groupId) {

        String username = principal.getUsername();

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.DELETE)) {
            return ResponseEntity.status(403).body("You do not have permission to delete this group.");
        }

        groupService.deleteGroup(username, groupId);
        return ResponseEntity.ok(Map.of(
                "message", "Group deleted successfully"
        ));
    }

    // ---------------- GET ALL GROUPS ----------------
    @GetMapping("/all")
    public ResponseEntity<?> getAllGroups(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        String username = principal.getUsername();

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.VIEW)) {
            return ResponseEntity.status(403).body("You do not have permission to view groups.");
        }

        PageResponse<GroupResponseDto> groupsPage = new PageResponse<>(groupService.getAllGroups(username, PageRequest.of(page, size), null));
        return ResponseEntity.ok(groupsPage);
    }

    // Optional: Wrapper for pageable response (DTO-friendly)
    public record PageResponse<T>(Page<T> content) {}
}
