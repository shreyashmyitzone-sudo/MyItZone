package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.PackageServiceImpl;
import com.myitzone.Service.ServiceImpl.AppServiceImpl;
import com.myitzone.dto.ManagePackageResponse;
import com.myitzone.dto.PackageRequest;
import com.myitzone.entity.AppPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/super-admin-one/packages")
public class PackageController {

    private final PackageServiceImpl packageServiceImpl;
    private final AppServiceImpl appService; // needed for manage button

    public PackageController(PackageServiceImpl packageServiceImpl,
                             AppServiceImpl appService) {
        this.packageServiceImpl = packageServiceImpl;
        this.appService = appService;
    }

    // ------------------ Create package ------------------
    @PostMapping
    public String createPackage(@RequestBody PackageRequest req) {
        return packageServiceImpl.createPackage(req);
    }

    // ------------------ List all packages ------------------
    @GetMapping
    public ResponseEntity<Page<AppPackage>> getAllPackages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<AppPackage> packages = packageServiceImpl.getAllPackages(pageable);
        return ResponseEntity.ok(packages);
    }

    // ------------------ Get packages for Manage button ------------------
    @GetMapping("/manage-packages")
    public ResponseEntity<?> getAllPackagesForSelection(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ManagePackageResponse> packagePage = appService.getAllPackagesForSelection(pageable);

        return ResponseEntity.ok(Map.of(
                "content", packagePage.getContent(),
                "currentPage", packagePage.getNumber(),
                "totalItems", packagePage.getTotalElements(),
                "totalPages", packagePage.getTotalPages()
        ));
    }


    // ------------------ Edit package ------------------
    @PutMapping("/{packageId}")
    public String editPackage(@PathVariable Long packageId, @RequestBody PackageRequest req) {
        return packageServiceImpl.editPackage(packageId, req);
    }

    // ------------------ Delete package ------------------
    @DeleteMapping("/{packageId}")
    public String deletePackage(@PathVariable Long packageId) {
        return packageServiceImpl.deletePackage(packageId);
    }
}