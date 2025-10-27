package com.myitzone.controller;

import com.myitzone.Service.AppService;
import com.myitzone.dto.EnquiryProcessRequest;
import com.myitzone.dto.EnquiryRequest;
import com.myitzone.dto.EnquiryResponse;
import com.myitzone.dto.PotentialCustomerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enquiries")
@RequiredArgsConstructor
public class EnquiryController {

    private final AppService appService;

    // Representative buys package and gets the enquiry response
    @PostMapping("/buy")
    public ResponseEntity<EnquiryResponse> buyPackage(@RequestBody EnquiryRequest req) {
        EnquiryResponse response = appService.buyPackage(req, null); // null for token, if not needed
        return ResponseEntity.ok(response);
    }

    // Super Admin fetches all enquiries
    @GetMapping
    public ResponseEntity<?> getAllEnquiries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<EnquiryResponse> enquiryPage = appService.getAllEnquiries(pageable);

        return ResponseEntity.ok(Map.of(
                "content", enquiryPage.getContent(),
                "currentPage", enquiryPage.getNumber(),
                "totalItems", enquiryPage.getTotalElements(),
                "totalPages", enquiryPage.getTotalPages()
        ));
    }

    // Fetch enquiry by representative ID
    @GetMapping("/representative/{repId}")
    public ResponseEntity<EnquiryResponse> getRepresentativeEnquiry(@PathVariable Long repId) {
        EnquiryResponse response = appService.getRepresentativeEnquiry(repId);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/potential-customers")
    @PreAuthorize("hasRole('SUPER_ADMIN_ONE')")
    public ResponseEntity<List<PotentialCustomerResponse>> getPotentialCustomers() {
        List<PotentialCustomerResponse> potentialCustomers = appService.getPotentialCustomers();
        return ResponseEntity.ok(potentialCustomers);
    }

    @PostMapping("/process")
    public String processEnquiry(@RequestBody EnquiryProcessRequest request) {
        return appService.processEnquiry(request);
    }
}