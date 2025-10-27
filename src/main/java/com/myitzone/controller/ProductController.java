package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.ProductServiceImpl;
import com.myitzone.Service.ServiceImpl.PermissionsService;
import com.myitzone.dto.CreateProductRequest;
import com.myitzone.dto.ProductMasterDTO;
import com.myitzone.dto.UpdateProductRequest;
import com.myitzone.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductServiceImpl productService;
    private final PermissionsService permissionsService;

    private static final String SUBMODULE_NAME = "Product Master";

    // ---------------- CREATE PRODUCT ----------------
    @PostMapping("/create")
    public ResponseEntity<?> createProduct(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestBody CreateProductRequest request) {

        String username = principal.getUsername();

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.CREATE)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "No permission to create product in submodule: " + SUBMODULE_NAME));
        }

        Product product = productService.createProduct(username, request);
        ProductMasterDTO dto = productService.mapToDTO(product);

        return ResponseEntity.ok(Map.of(
                "message", "Product created successfully",
                "product", dto
        ));
    }

    // ---------------- UPDATE PRODUCT ----------------
    @PutMapping("/update/{productId}")
    public ResponseEntity<?> updateProduct(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long productId,
            @RequestBody UpdateProductRequest request) {

        String username = principal.getUsername();
        Product product = productService.getProductById(productId);

        Long companyId = product.getCompany() != null ? product.getCompany().getId() : null;

        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, PermissionsService.Action.UPDATE)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "No permission to update product in submodule: " + SUBMODULE_NAME));
        }

        productService.updateProduct(username, request);
        return ResponseEntity.ok(Map.of("message", "Product updated successfully"));
    }

    // ---------------- DELETE PRODUCT ----------------
    @DeleteMapping("/delete/{productId}")
    public ResponseEntity<?> deleteProduct(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @PathVariable Long productId) {

        String username = principal.getUsername();
        Product product = productService.getProductById(productId);

        Long companyId = product.getCompany() != null ? product.getCompany().getId() : null;

        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, PermissionsService.Action.DELETE)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "No permission to delete product in submodule: " + SUBMODULE_NAME));
        }

        productService.deleteProduct(username, productId);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
    }

    // ---------------- GET ALL PRODUCTS ----------------
    @GetMapping("/all")
    public ResponseEntity<?> getAllProducts(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        String username = principal.getUsername();
        Pageable pageable = PageRequest.of(page, size);

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.VIEW)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "No permission to view products in submodule: " + SUBMODULE_NAME));
        }

        Page<ProductMasterDTO> productPage = productService.getAllProducts(username, search, pageable);

        return ResponseEntity.ok(Map.of(
                "content", productPage.getContent(),
                "currentPage", productPage.getNumber(),
                "totalItems", productPage.getTotalElements(),
                "totalPages", productPage.getTotalPages()
        ));
    }
}
