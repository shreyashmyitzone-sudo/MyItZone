package com.myitzone.controller;

import com.myitzone.Service.AuthService;
import com.myitzone.Service.AppService;
import com.myitzone.config.JwtUtil;
import com.myitzone.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final AppService appService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, AppService appService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.appService = appService;
        this.jwtUtil = jwtUtil;
    }

    // -------------------- SUPER_ADMIN_ONE REGISTER --------------------
    @PostMapping("/register-superadmin")
    public ResponseEntity<String> registerSuperAdmin(@RequestBody CompanyRepresentativeRegisterRequest req) {
        authService.registerSuperAdminOne(req);
        log.info("SUPER_ADMIN_ONE registered: {}", req.getUsername());
        return ResponseEntity.ok("SUPER_ADMIN_ONE registered successfully! 🎉");
    }
    // -------------------- SUPER_ADMIN_ONE LOGIN --------------------
    @PostMapping("/login-superadmin")
    public ResponseEntity<LoginResponse> loginSuperAdmin(@RequestBody AuthRequest req) {
        AuthResponse response = authService.loginSuperAdminOne(req);
        log.info("SUPER_ADMIN_ONE logged in: {}", req.getUsername());
        return ResponseEntity.ok(new LoginResponse("SUPER_ADMIN_ONE logged in successfully!", response.getToken()));
    }

    // -------------------- SUPER_ADMIN_TWO REGISTER --------------------
    @PostMapping("/register-superadmin2")
    public ResponseEntity<String> registerSuperAdminTwo(@RequestBody SuperAdminTwoRegisterRequest req) {
        // Service ab MessageResponse return karega
        MessageResponse response = authService.registerSuperAdminTwo(req, "superadmin1"); // creator
        return ResponseEntity.ok(response.getMessage()); // sirf message dikhayega, token nahi
    }

    // -------------------- SUPER_ADMIN_TWO LOGIN (Company Specific) --------------------
    @PostMapping("/login-superadmin2/{companySlug}")
    public ResponseEntity<LoginResponse> loginSuperAdminTwo(
            @PathVariable String companySlug,
            @RequestBody AuthRequest req) {

        AuthResponse authResponse = authService.loginSuperAdminTwo(req, companySlug);
        return ResponseEntity.ok(
                new LoginResponse("SUPER_ADMIN_TWO logged in successfully!", authResponse.getToken())
        );
    }


    // -------------------- COMPANY REPRESENTATIVE REGISTER --------------------
    @PostMapping("/register-representative")
    public ResponseEntity<String> registerRepresentative(@RequestBody CompanyRepresentativeRegisterRequest req) {
        String result = appService.registerRepresentative(req); // returns simple message
        log.info("Company Representative registered: {}", req.getUsername());
        return ResponseEntity.ok(result);
    }


    // -------------------- COMPANY REPRESENTATIVE LOGIN --------------------
    @PostMapping("/login-representative")
    public ResponseEntity<LoginResponse> loginRepresentative(@RequestBody AuthRequest req) {
        AuthResponse response = authService.loginRepresentative(req); // should call service that generates JWT
        log.info("Company Admin logged in: {}", req.getUsername());
        return ResponseEntity.ok(
                new LoginResponse("Company Admin logged in successfully!", response.getToken())
        );
    }


    // -------------------- COMPANY ADMIN LOGIN --------------------
    @PostMapping("/login-company-admin")
    public ResponseEntity<LoginResponse> loginCompanyAdmin(@RequestBody CompanyAdminAuthRequest request) {
        AuthResponse response = authService.loginCompanyAdmin(request);
        log.info("Company Admin logged in: {}", request.getAdminUsername());
        return ResponseEntity.ok(new LoginResponse("Company Admin logged in successfully!", response.getToken()));
    }

    // -------------------- GET REPRESENTATIVE ENQUIRY --------------------
    @GetMapping("/representative/{repId}/enquiry")
    public ResponseEntity<EnquiryResponse> getRepresentativeEnquiry(@PathVariable Long repId) {
        EnquiryResponse response = appService.getRepresentativeEnquiry(repId);
        log.info("Enquiry fetched for representative ID: {}", repId);
        return ResponseEntity.ok(response);
    }

    // -------------------- USER LOGIN --------------------
    @PostMapping("/login-user")
    public ResponseEntity<LoginResponse> loginUser(@RequestBody AuthRequest req) {
        AuthResponse response = authService.loginUser(req); // delegate to service
        log.info("User logged in: {}", req.getUsername());
        return ResponseEntity.ok(new LoginResponse("User logged in successfully!", response.getToken()));
    }

}