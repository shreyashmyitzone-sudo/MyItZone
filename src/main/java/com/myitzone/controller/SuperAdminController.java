package com.myitzone.controller;

import com.myitzone.Service.AppService;
import com.myitzone.Service.CompanyService;
import com.myitzone.dto.CompanyCreationResponse;
import com.myitzone.dto.CompanyRequest;
import com.myitzone.dto.CompanyResponse;
import com.myitzone.dto.CompanyWithEnquiryResponse;
import com.myitzone.dto.EnquiryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/superadmin")
@RequiredArgsConstructor
public class SuperAdminController {

    private final AppService appService;
    private final CompanyService companyService;

    // ------------------ GET REPRESENTATIVE PACKAGES ------------------
    @GetMapping("/representative/{repId}/packages")
    public EnquiryResponse getRepresentativePackages(@PathVariable Long repId) {
        return appService.getRepresentativeEnquiry(repId);
    }

    // ------------------ CREATE COMPANY ------------------
    @PostMapping("/companies")
    public CompanyCreationResponse createCompany(@RequestBody CompanyRequest req,
                                                 @RequestHeader("createdBy") String createdBy) {
        return companyService.createCompany(req, createdBy);
    }

    // ------------------ GET ALL COMPANIES ------------------
    @GetMapping("/companies")
    public ResponseEntity<Page<CompanyResponse>> getAllCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<CompanyResponse> companiesPage = companyService.getAll(pageable);
        return ResponseEntity.ok(companiesPage);
    }


    // ------------------ GET SINGLE COMPANY ------------------
    @GetMapping("/companies/{id}")
    public CompanyWithEnquiryResponse getCompanyById(@PathVariable Long id) {
        // Service now returns CompanyWithEnquiryResponse
        return companyService.getCompanyById(id);
    }

    // ------------------ UPDATE COMPANY ------------------
    @PutMapping("/companies/{id}")
    public CompanyResponse updateCompany(@PathVariable Long id,
                                         @RequestBody CompanyRequest req) {
        var updated = com.myitzone.entity.Company.builder()
                .name(req.getName())
                .fromDate(req.getFromDate())
                .toDate(req.getToDate())
                .address(req.getAddress())
                .typeOfBusiness(req.getTypeOfBusiness())
                .contactPerson(req.getContactPerson())
                .mobileNumber(req.getMobileNumber())
                .email(req.getEmail())
                .build();

        var saved = companyService.updateCompany(id, updated);
        return CompanyResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .address(saved.getAddress())
                .contact(saved.getContactPerson())
                .urlSlug(saved.getUrlSlug())
                .createdBy(saved.getCreatedBy())
                .active(saved.isActive())
                .build();
    }

    // ------------------ DELETE COMPANY ------------------
    @DeleteMapping("/companies/{id}")
    public String deleteCompany(@PathVariable Long id) {
        return companyService.deleteCompany(id);
    }
}