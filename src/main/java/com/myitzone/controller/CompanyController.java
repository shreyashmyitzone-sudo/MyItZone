package com.myitzone.controller;

import com.myitzone.Service.CompanyService;
import com.myitzone.dto.CompanyCreationResponse;
import com.myitzone.dto.CompanyRequest;
import com.myitzone.dto.CompanyResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    /**
     * Create company
     * Allowed: SUPER_ADMIN_ONE only
     * (since aapke requirement me ONE hi new company bana sakta hai)
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('SUPER_ADMIN_ONE')")
    public ResponseEntity<CompanyCreationResponse> create(@RequestBody CompanyRequest req,
                                                          Authentication auth) {
        log.info("📌 User '{}' is creating company '{}'", auth.getName(), req.getName());
        CompanyCreationResponse response = companyService.createCompany(req, auth.getName());
        log.info("✅ Company '{}' created with admin '{}'", response.getCompanyName(), response.getAdminUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * View all companies
     * Allowed: SUPER_ADMIN_ONE and SUPER_ADMIN_TWO
     */
    @GetMapping
// @PreAuthorize("hasAnyRole('SUPER_ADMIN_ONE','SUPER_ADMIN_TWO')")
    public ResponseEntity<Page<CompanyResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<CompanyResponse> companiesPage = companyService.getAll(pageable);
        return ResponseEntity.ok(companiesPage);
    }


    @GetMapping("/{companyId}")
    public CompanyResponse getCompany(@PathVariable Long companyId) {
        return companyService.getCompanyWithDetails(companyId);
    }
}
