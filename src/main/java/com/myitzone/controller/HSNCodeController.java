package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.HSNCodeServiceImpl;
import com.myitzone.dto.HSNCodeRequest;
import com.myitzone.dto.HSNCodeResponse;
import com.myitzone.entity.HSNCode;
import com.myitzone.entity.ItemType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/hsn")
@RequiredArgsConstructor
public class HSNCodeController {

    private final HSNCodeServiceImpl hsnCodeService;

    // ---------------- CREATE ----------------
    @PostMapping("/create")
    public ResponseEntity<HSNCodeResponse> createHSNCode(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestBody HSNCodeRequest request) {

        HSNCode hsnCode = HSNCode.builder()
                .hsnCode(request.getHsnCode())
                .itemType(request.getItemType() != null ? ItemType.valueOf(request.getItemType().toUpperCase()) : null)
                .description(request.getDescription())
                .build();

        return ResponseEntity.ok(
                hsnCodeService.createHSNCode(principal.getUsername(), hsnCode, request.getGstTaxName())
        );
    }

    // ---------------- UPDATE ----------------
    @PutMapping("/update/{id}")
    public ResponseEntity<HSNCodeResponse> updateHSNCode(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long id,
            @RequestBody HSNCodeRequest request) {

        HSNCode hsnCode = HSNCode.builder()
                .hsnCode(request.getHsnCode())
                .itemType(request.getItemType() != null ? ItemType.valueOf(request.getItemType().toUpperCase()) : null)
                .description(request.getDescription())
                .build();

        return ResponseEntity.ok(
                hsnCodeService.updateHSNCode(principal.getUsername(), id, hsnCode)
        );
    }

    // ---------------- DELETE ----------------
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteHSNCode(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long id) {

        hsnCodeService.deleteHSNCode(principal.getUsername(), id);
        return ResponseEntity.ok("HSN Code deleted successfully");
    }

    // ---------------- GET ALL ----------------
    @GetMapping("/all")
    public ResponseEntity<Page<HSNCodeResponse>> getAllHSNCodes(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        Page<HSNCodeResponse> hsnPage = hsnCodeService.getAllHSNCodes(principal.getUsername(), search, PageRequest.of(page, size));
        return ResponseEntity.ok(hsnPage);
    }

    // ---------------- GET BY ID ----------------
    @GetMapping("/{id}")
    public ResponseEntity<HSNCodeResponse> getHSNCodeById(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long id) {

        return ResponseEntity.ok(hsnCodeService.getHSNCodeById(principal.getUsername(), id));
    }

    // ---------------- UPLOAD EXCEL ----------------
    @PostMapping(value = "/upload-excel", consumes = "multipart/form-data")
    public ResponseEntity<String> uploadHSNExcel(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam("file") MultipartFile file) {

        String username = principal.getUsername();
        log.info("🔹 User '{}' started uploading HSN Excel file: '{}'", username, file.getOriginalFilename());

        try {
            hsnCodeService.uploadHSNCodeExcel(username, file);
            log.info("✅ User '{}' successfully uploaded HSN Excel file: '{}'", username, file.getOriginalFilename());
            return ResponseEntity.ok("HSN Codes uploaded successfully from Excel");
        } catch (Exception e) {
            log.error("❌ Failed to upload HSN Excel by '{}'. Error: {}", username, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload HSN Codes: " + e.getMessage());
        }
    }
}