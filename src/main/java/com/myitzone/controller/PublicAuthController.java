package com.myitzone.controller;

import com.myitzone.Service.AuthService;
import com.myitzone.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public/auth")
@RequiredArgsConstructor
@Slf4j
public class PublicAuthController {

    private final AuthService authService;

//    @PostMapping("/register")
//    public ResponseEntity<CompanyRegisterResponse> registerCompany(
//            @Valid @RequestBody CompanyRegisterRequest req) {
//
//        log.info("➡️ Register company request: {}", req.getCompanyName());
//        CompanyRegisterResponse response = authService.registerCompany(req);
//        return ResponseEntity.ok(response);
//    }

//    @PostMapping("/login")
//    public ResponseEntity<AuthResponse> login(
//            @RequestBody AuthRequest req) {
//
//        log.info("➡️ Login request: {}", req.getUsername());
//        AuthResponse response = authService.loginCompany(req);
//        return ResponseEntity.ok(response);
//    }
}
