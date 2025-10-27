package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.dto.HSNCodeResponse;
import com.myitzone.entity.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class HSNCodeServiceImpl {

    private final HSNCodeRepository hsnCodeRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;
    private final GstTaxMasterRepository gstTaxMasterRepository;

    private static final String SUBMODULE_NAME = "HSN Master";

    // ---------------- CREATE ----------------
    @Transactional
    public HSNCodeResponse createHSNCode(String username, HSNCode hsnCode, String gstTaxName) {
        Object userOrAdmin = getUserOrAdminFromUsername(username);

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.CREATE)) {
            throw new RuntimeException("No permission to create HSN Code");
        }

        // Set audit
        hsnCode.setCreatedBy(userOrAdmin instanceof User ? (User) userOrAdmin : null);
        hsnCode.setCreatedByAdmin(userOrAdmin instanceof CompanyAdmin ? (CompanyAdmin) userOrAdmin : null);

        // Set GST tax if provided
        if (gstTaxName != null && !gstTaxName.isBlank()) {
            GstTaxMaster gstTax = gstTaxMasterRepository.findByTaxNameAndStateCentralTax(
                            gstTaxName.trim(), StateCentralTax.IGST)
                    .orElseThrow(() -> new RuntimeException("IGST not found for GST: " + gstTaxName));
            hsnCode.setGstTax(gstTax);
            hsnCode.setTaxPercent(gstTax.getTaxPercent());
        }

        hsnCodeRepository.save(hsnCode);
        return mapToResponse(hsnCode);
    }

    // ---------------- UPDATE ----------------
    @Transactional
    public HSNCodeResponse updateHSNCode(String username, Long id, HSNCode updatedHSN) {
        HSNCode existing = hsnCodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HSN Code not found"));

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.UPDATE)) {
            throw new RuntimeException("No permission to update HSN Code");
        }

        existing.setHsnCode(updatedHSN.getHsnCode());
        existing.setTaxPercent(updatedHSN.getTaxPercent());
        existing.setItemType(updatedHSN.getItemType());
        existing.setDescription(updatedHSN.getDescription());

        hsnCodeRepository.save(existing);
        return mapToResponse(existing);
    }

    // ---------------- DELETE ----------------
    @Transactional
    public void deleteHSNCode(String username, Long id) {
        HSNCode existing = hsnCodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HSN Code not found"));

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.DELETE)) {
            throw new RuntimeException("No permission to delete HSN Code");
        }

        hsnCodeRepository.delete(existing);
    }

    // ---------------- GET ALL ----------------
    public Page<HSNCodeResponse> getAllHSNCodes(String username, String search, Pageable pageable) {
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("No permission to view HSN Codes");
        }

        Page<HSNCode> page;
        if (search == null || search.isEmpty()) {
            page = hsnCodeRepository.findAll(pageable);
        } else {
            try {
                Long hsn = Long.parseLong(search);
                page = hsnCodeRepository.findByHsnCodeOrDescriptionContainingIgnoreCase(hsn, search, pageable);
            } catch (NumberFormatException e) {
                page = hsnCodeRepository.findByDescriptionContainingIgnoreCase(search, pageable);
            }
        }

        return page.map(this::mapToResponse);
    }

    // ---------------- GET BY ID ----------------
    public HSNCodeResponse getHSNCodeById(String username, Long id) {
        HSNCode existing = hsnCodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HSN Code not found"));

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("No permission to view HSN Code");
        }

        return mapToResponse(existing);
    }

    // ---------------- EXCEL UPLOAD ----------------
    @Transactional
    public void uploadHSNCodeExcel(String username, MultipartFile file) {
        Object userOrAdmin = getUserOrAdminFromUsername(username);

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.CREATE)) {
            throw new RuntimeException("No permission to upload HSN Codes");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Cell hsnCell = row.getCell(0);
                if (hsnCell == null || hsnCell.toString().trim().isEmpty()) continue;

                Long hsnCode;
                try {
                    hsnCode = Long.parseLong(hsnCell.toString().replaceAll("[^0-9]", "").trim());
                } catch (Exception e) {
                    continue;
                }

                Double taxPercent = row.getCell(1) != null ? row.getCell(1).getNumericCellValue() : null;
                ItemType itemType = null;
                if (row.getCell(2) != null) {
                    try { itemType = ItemType.valueOf(row.getCell(2).getStringCellValue().trim().toUpperCase()); } catch (Exception ignored) {}
                }
                String description = row.getCell(3) != null ? row.getCell(3).getStringCellValue().trim() : null;

                HSNCode hsn = new HSNCode();
                hsn.setHsnCode(hsnCode);
                hsn.setTaxPercent(taxPercent);
                hsn.setItemType(itemType);
                hsn.setDescription(description);
                hsn.setCreatedBy(userOrAdmin instanceof User ? (User) userOrAdmin : null);
                hsn.setCreatedByAdmin(userOrAdmin instanceof CompanyAdmin ? (CompanyAdmin) userOrAdmin : null);

                hsnCodeRepository.save(hsn);
            }
            workbook.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload HSN Excel", e);
        }
    }

    // ---------------- HELPER ----------------
    private HSNCodeResponse mapToResponse(HSNCode hsn) {
        return HSNCodeResponse.builder()
                .id(hsn.getId())
                .hsnCode(hsn.getHsnCode())
                .taxPercent(hsn.getTaxPercent() != null ? hsn.getTaxPercent().intValue() : 0)
                .itemType(hsn.getItemType() != null ? hsn.getItemType().name() : null)
                .description(hsn.getDescription())
                .build();
    }

    private Object getUserOrAdminFromUsername(String username) {
        return userRepository.findByUsername(username)
                .<Object>map(u -> u)
                .orElseGet(() -> companyAdminRepository.findByUsername(username)
                        .<Object>map(a -> a)
                        .orElseGet(() -> superAdminTwoRepository.findByUsername(username)
                                .orElseThrow(() -> new RuntimeException("User/Admin not found: " + username))));
    }
}
