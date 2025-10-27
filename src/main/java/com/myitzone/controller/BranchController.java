//package com.myitzone.controller;
//
//import com.myitzone.dto.PurchasedPackageResponse;
//import com.myitzone.dto.SubmodulePrintingDTO;
//import com.myitzone.entity.Branch;
//import com.myitzone.entity.BranchPrintingDetails;
//import com.myitzone.Service.ServiceImpl.BranchServiceImpl;
//import com.myitzone.entity.EwayDetails;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/branches")
//@RequiredArgsConstructor
//public class BranchController {
//
//    private final BranchServiceImpl branchService;
//
//    // --- Create Branch (Tab 1) ---
//    @PostMapping("/create")
//    public ResponseEntity<Branch> createBranch(
//            @RequestBody @Valid Branch branch,
//            Authentication authentication) {
//
//        String username = authentication.getName();
//
//        // Call service that already checks permissions + MSME + GST + PAN + default branch
//        Branch savedBranch = branchService.createBranch(username, branch);
//
//        return ResponseEntity.ok(savedBranch);
//    }
//
//    // --- Add Printing Details (Tab 2) ---
//    @PostMapping("/{branchId}/printing-details")
//    public ResponseEntity<Branch> addPrintingDetails(
//            @PathVariable Long branchId,
//            @RequestBody @Valid BranchPrintingDetails printingDetails,
//            Authentication authentication) {
//
//        String username = authentication.getName();
//
//        // Optional: check dynamic permissions
//        // branchService.checkPermission(username, "Branch", "Printing Details", "create");
//
//        Branch branch = branchService.getBranchById(branchId);
//        branch.setPrintingDetails(printingDetails);
//        Branch updatedBranch = branchService.updateBranch(branchId, branch);
//        return ResponseEntity.ok(updatedBranch);
//    }
//
//    // --- Save Submodule Printing Details (Tab 2) ---
//    @PostMapping("/{branchId}/submodule-printings")
//    public ResponseEntity<Branch> saveSubmodulePrintings(
//            @PathVariable Long branchId,
//            @RequestBody List<@Valid SubmodulePrintingDTO> printingDTOs,
//            Authentication authentication) {
//
//        String username = authentication.getName();
//
//        // Optional: check dynamic permissions
//        // branchService.checkPermission(username, "Branch", "Submodule Printing", "create");
//
//        Branch updatedBranch = branchService.saveSubmodulePrintingDetails(branchId, printingDTOs);
//        return ResponseEntity.ok(updatedBranch);
//    }
//
//    // --- Get Branch by ID ---
//    @GetMapping("/{branchId}")
//    public ResponseEntity<Branch> getBranch(@PathVariable Long branchId) {
//        Branch branch = branchService.getBranchById(branchId);
//        return ResponseEntity.ok(branch);
//    }
//
//    // --- Get Purchased Packages with Submodules for Branch ---
//    @GetMapping("/{branchId}/purchased-packages")
//    public ResponseEntity<List<PurchasedPackageResponse>> getPurchasedPackages(@PathVariable Long branchId) {
//        List<PurchasedPackageResponse> response = branchService.getPurchasedPackages(branchId);
//        return ResponseEntity.ok(response);
//    }
//
//    @PutMapping("/{branchId}/full")
//    public ResponseEntity<Branch> updateBranchWithSubmodules(
//            @PathVariable Long branchId,
//            @RequestBody Map<String, Object> updateRequest,
//            Authentication authentication) {
//
//        String username = authentication.getName();
//
//        // Pass to service method that handles:
//        // - basic branch info
//        // - printing details
//        // - submodule printings
//        // - defaultBranch logic
//        Branch updatedBranch = branchService.updateBranchWithSubmodules(branchId, updateRequest);
//
//        return ResponseEntity.ok(updatedBranch);
//    }
//
//
////    @PutMapping("/{branchId}/full")
////    public ResponseEntity<Branch> updateBranchWithSubmodules(
////            @PathVariable Long branchId,
////            @RequestBody Map<String, Object> updateRequest) {
////        Branch branch = branchService.updateBranchWithSubmodules(branchId, updateRequest);
////        return ResponseEntity.ok(branch);
////    }
//
//    // --- Delete Branch ---
//    @DeleteMapping("/{branchId}")
//    public ResponseEntity<String> deleteBranch(@PathVariable Long branchId) {
//        branchService.deleteBranch(branchId);
//        return ResponseEntity.ok("Branch deleted successfully");
//    }
//
//    // --- Get All Branches for logged-in user's company ---
//    @GetMapping("/all")
//    public ResponseEntity<List<Branch>> getAllBranches(Authentication authentication) {
//        String username = authentication.getName();
//        List<Branch> branches = branchService.getAllBranches(username);
//        return ResponseEntity.ok(branches);
//    }
//    @PostMapping("/{branchId}/eway")
//    public ResponseEntity<Branch> saveEwayDetails(
//            @PathVariable Long branchId,
//            @RequestBody EwayDetails ewayDetails) {
//
//        Branch updated = branchService.updateEwayDetails(branchId, ewayDetails);
//        return ResponseEntity.ok(updated);
//    }
//
//    @PutMapping("/{branchId}/terms")
//    public ResponseEntity<Branch> updateTermsAndJurisdiction(
//            @PathVariable Long branchId,
//            @RequestBody Map<String, String> data) {
//
//        Branch branch = branchService.getBranchById(branchId);
//        branch.setSubjectJurisdiction(data.getOrDefault("subjectJurisdiction", branch.getSubjectJurisdiction()));
//        branch.setGodownAddress(data.getOrDefault("godownAddress", branch.getGodownAddress()));
//        branch.setTermsAndCondTitle(data.getOrDefault("termsAndCondTitle", branch.getTermsAndCondTitle()));
//        branch.setTermsData(data.getOrDefault("termsData", branch.getTermsData()));
//
//        Branch updated = branchService.updateBranch(branchId, branch);
//        return ResponseEntity.ok(updated);
//    }
//}
