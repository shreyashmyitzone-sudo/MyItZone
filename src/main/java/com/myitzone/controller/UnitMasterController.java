//package com.myitzone.controller;
//import com.myitzone.Service.ServiceImpl.UnitMasterServiceImpl;
//import com.myitzone.Service.ServiceImpl.PermissionsService;
//import com.myitzone.dto.UnitMasterDTO;
//import com.myitzone.entity.UnitMaster;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/unit-master")
//@RequiredArgsConstructor
//public class UnitMasterController {
//
//    private final UnitMasterServiceImpl unitMasterService;
//    private final PermissionsService permissionsService;
//
//    public record CreateUnitRequest(String mainModuleName, String subModuleName,
//                                    String unitName, String gstUom, String description) {}
//
//    // ---------------- CREATE UNIT ----------------
//    @PostMapping("/create")
//    public ResponseEntity<String> createUnit(
//            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
//            @RequestBody CreateUnitRequest request) {
//
//        String username = principal.getUsername();
//
//        boolean allowed = permissionsService.hasSubmodulePermission(
//                username,
//                request.mainModuleName(),
//                request.subModuleName(),
//                "create"
//        );
//
//        if (!allowed) {
//            return ResponseEntity.status(403)
//                    .body("No permission to create unit in submodule: " + request.subModuleName());
//        }
//
//        unitMasterService.createUnit(username, request.mainModuleName(), request.subModuleName(),
//                request.unitName(), request.gstUom(), request.description());
//
//        return ResponseEntity.ok("Unit created successfully");
//    }
//
//    // ---------------- UPDATE UNIT ----------------
//    @PutMapping("/update/{unitId}")
//    public ResponseEntity<String> updateUnit(
//            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
//            @PathVariable Long unitId,
//            @RequestBody CreateUnitRequest request) {
//
//        String username = principal.getUsername();
//
//        boolean allowed = permissionsService.hasSubmodulePermission(
//                username,
//                request.mainModuleName(),
//                request.subModuleName(),
//                "update"
//        );
//
//        if (!allowed) {
//            return ResponseEntity.status(403)
//                    .body("No permission to update unit in submodule: " + request.subModuleName());
//        }
//
//        unitMasterService.updateUnit(username, request.mainModuleName(), request.subModuleName(),
//                unitId, request.unitName(), request.gstUom(), request.description());
//
//        return ResponseEntity.ok("Unit updated successfully");
//    }
//
//    // ---------------- DELETE UNIT ----------------
//    @DeleteMapping("/delete/{unitId}")
//    public ResponseEntity<String> deleteUnit(
//            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
//            @PathVariable Long unitId) {
//
//        String username = principal.getUsername();
//        unitMasterService.deleteUnit(username, unitId);
//        return ResponseEntity.ok("Unit deleted successfully");
//    }
//
//    // ---------------- GET ALL UNITS ----------------
//    @GetMapping("/all")
//    public ResponseEntity<?> getAllUnits(
//            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
//            @RequestParam(required = false) String search,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size) {
//
//        String username = principal.getUsername();
//        Pageable pageable = PageRequest.of(page, size);
//
//        Page<UnitMasterDTO> unitPage = unitMasterService.getAllUnits(username, search, pageable);
//
//        return ResponseEntity.ok(Map.of(
//                "content", unitPage.getContent(),
//                "currentPage", unitPage.getNumber(),
//                "totalItems", unitPage.getTotalElements(),
//                "totalPages", unitPage.getTotalPages()
//        ));
//    }
//}
