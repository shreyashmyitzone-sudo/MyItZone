package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.SuperAdminTwoServiceImpl;
import com.myitzone.dto.UserRequest;
import com.myitzone.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/superadmin2")
@RequiredArgsConstructor
public class UserManagementController {

    private final SuperAdminTwoServiceImpl superAdminTwoService;
    @PostMapping("/users")
    public ResponseEntity<String> createUser(@RequestBody UserRequest request) {
        // SA2 can create users always
        superAdminTwoService.createUserAsSA2(request);
        return ResponseEntity.ok("User created successfully");
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<String> updateUser(@PathVariable Long userId,
                                             @RequestBody UserRequest request) {
        superAdminTwoService.updateUserAsSA2(userId, request);
        return ResponseEntity.ok("User updated successfully");
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable Long userId) {
        superAdminTwoService.deleteUserAsSA2(userId);
        return ResponseEntity.ok("User deleted successfully");
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<UserResponse> usersPage = superAdminTwoService.getAllUsers(pageable);

        Map<String, Object> response = Map.of(
                "content", usersPage.getContent(),
                "currentPage", usersPage.getNumber(),
                "totalItems", usersPage.getTotalElements(),
                "totalPages", usersPage.getTotalPages()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
        UserResponse user = superAdminTwoService.getUserById(userId);
        return ResponseEntity.ok(user);
    }
}