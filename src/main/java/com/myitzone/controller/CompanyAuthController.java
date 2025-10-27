package com.myitzone.controller;
import com.myitzone.Service.AuthService;
import com.myitzone.dto.AuthRequest;
import com.myitzone.dto.AuthResponse;
import com.myitzone.dto.CompanyRegisterRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.myitzone.Service.AuthService;
import com.myitzone.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/company/auth")
public class CompanyAuthController {

    private final AuthService authService;

    public CompanyAuthController(AuthService authService) {
        this.authService = authService;
    }

//    // Register a new company
//    @PostMapping("/register")
//    public ResponseEntity<CompanyRegisterResponse> registerCompany(@RequestBody CompanyRegisterRequest request) {
//        log.info("➡️ Registering company: {}", request.getCompanyName());
//        CompanyRegisterResponse response = authService.registerCompany(request);
//        return ResponseEntity.ok(response);
//    }

    // Login as company admin
//    @PostMapping("/login")
//    public ResponseEntity<AuthResponse> loginCompany(@RequestBody AuthRequest request) {
//        log.info("➡️ Company admin login request: {}", request.getUsername());
//        AuthResponse response = authService.loginCompany(request);
//        log.info("✅ Company admin login successful: {}", request.getUsername());
//        return ResponseEntity.ok(response);
//    }
}