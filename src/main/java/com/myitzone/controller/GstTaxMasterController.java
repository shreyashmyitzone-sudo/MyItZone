package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.GstTaxMasterServiceImpl;
import com.myitzone.Service.ServiceImpl.PermissionsService;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.config.JwtUtil;
import com.myitzone.dto.AppGroupDto;
import com.myitzone.dto.GstTaxMasterDTO;
import com.myitzone.dto.GstTaxMasterRequest;
import com.myitzone.entity.GstTaxMaster;
import com.myitzone.entity.OnValue;
import com.myitzone.entity.StateCentralTax;
import com.myitzone.entity.TaxTypeMaster;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gst-tax")
@RequiredArgsConstructor
public class GstTaxMasterController {

    private final GstTaxMasterServiceImpl gstTaxMasterService;
    private final PermissionsService permissionsService;
    private final JwtUtil jwtUtil;

    private static final String SUBMODULE_NAME = "GST Master";

    private void checkPermission(String username, Long companyId, String subModule, Action action) {
        boolean allowed = permissionsService.hasPermission(username, companyId, subModule, action);
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No permission to " + action.name().toLowerCase() + " in submodule: " + subModule);
        }
    }

    // ---------------- CREATE TAX ----------------
    @PostMapping("/create")
    public ResponseEntity<?> createTax(
            @RequestHeader("Authorization") String token,
            @RequestBody GstTaxMasterRequest request
    ) {
        String username = jwtUtil.extractUsername(token.replace("Bearer ", ""));
        List<GstTaxMaster> savedTaxes = gstTaxMasterService.createTax(
                username,
                request.getMainModule(),
                request.getSubModule(),
                request.getTaxName(),
                request.getTaxTypeId(),
                request.getTaxPercent(),
                request.getGroupUnder(),
                request.getPrintDescription(),
                request.getOnValue()
        );

        List<GstTaxMasterDTO> dtoList = savedTaxes.stream()
                .map(gstTaxMasterService::mapToDTO)
                .toList();

        return ResponseEntity.ok(Map.of(
                "message", "Tax created successfully",
                "taxes", dtoList
        ));
    }

    // ---------------- UPDATE TAX ----------------
    @PutMapping("/update/{taxId}")
    public ResponseEntity<String> updateTax(
            @RequestHeader("Authorization") String token,
            @PathVariable Long taxId,
            @RequestBody GstTaxMasterRequest request
    ) {
        String username = jwtUtil.extractUsername(token.replace("Bearer ", ""));
        GstTaxMaster tax = gstTaxMasterService.getTaxById(taxId);

        Long companyId = tax.getCompany() != null ? tax.getCompany().getId() : null;
        String subModule = request.getSubModule() != null ? request.getSubModule() : tax.getSubModuleName();

        checkPermission(username, companyId, subModule, Action.UPDATE);

        gstTaxMasterService.updateTax(
                username,
                taxId,
                request.getTaxName(),
                request.getTaxTypeId(),
                request.getTaxPercent(),
                request.getStateCentralTax() != null ? StateCentralTax.valueOf(request.getStateCentralTax()) : null,
                request.getGroupUnder(),
                request.getPrintDescription(),
                request.getOnValue() != null ? OnValue.valueOf(request.getOnValue()) : null
        );

        return ResponseEntity.ok("Tax updated successfully");
    }

    // ---------------- DELETE TAX ----------------
    @DeleteMapping("/delete/{taxId}")
    public ResponseEntity<String> deleteTax(
            @RequestHeader("Authorization") String token,
            @PathVariable Long taxId
    ) {
        String username = jwtUtil.extractUsername(token.replace("Bearer ", ""));
        GstTaxMaster tax = gstTaxMasterService.getTaxById(taxId);

        Long companyId = tax.getCompany() != null ? tax.getCompany().getId() : null;
        checkPermission(username, companyId, tax.getSubModuleName(), Action.DELETE);

        gstTaxMasterService.deleteTax(username, taxId);
        return ResponseEntity.ok("Tax deleted successfully");
    }

    // ---------------- GET ALL TAXES ----------------
    @GetMapping("/all")
    public ResponseEntity<?> getAllTaxes(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String username = jwtUtil.extractUsername(token.replace("Bearer ", ""));
        Pageable pageable = PageRequest.of(page, size);

        Page<GstTaxMasterDTO> taxPage = gstTaxMasterService.getAllTaxesDTO(username, search, pageable);

        return ResponseEntity.ok(Map.of(
                "content", taxPage.getContent(),
                "currentPage", taxPage.getNumber(),
                "totalItems", taxPage.getTotalElements(),
                "totalPages", taxPage.getTotalPages()
        ));
    }

    // ---------------- GET GROUPS FOR DROPDOWN ----------------
    @GetMapping("/groups")
    public ResponseEntity<List<AppGroupDto>> getGroupsForDropdown(
            @RequestHeader("Authorization") String token
    ) {
        String username = jwtUtil.extractUsername(token.replace("Bearer ", ""));
        List<AppGroupDto> groups = gstTaxMasterService.getGroupsForCompany(username);
        return ResponseEntity.ok(groups);
    }

    // ---------------- CREATE TAX TYPE ----------------
    @PostMapping("/tax-type/create")
    public ResponseEntity<String> createTaxType(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        TaxTypeMaster taxType = gstTaxMasterService.createTaxType(name);
        return ResponseEntity.ok("Tax type created successfully: " + taxType.getName());
    }

    @GetMapping("/tax-type/all")
    public ResponseEntity<List<TaxTypeMaster>> getAllTaxTypes() {
        List<TaxTypeMaster> taxTypes = gstTaxMasterService.getAllTaxTypes();
        return ResponseEntity.ok(taxTypes);
    }
}
