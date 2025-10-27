package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.dto.AppGroupDto;
import com.myitzone.dto.GstTaxMasterDTO;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GstTaxMasterServiceImpl {

    private final GstTaxMasterRepository gstTaxMasterRepository;
    private final GroupRepository groupRepository;
    private final TaxTypeMasterRepository taxTypeMasterRepository;
    private final PermissionsService permissionsService;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;

    private static final String SUBMODULE_NAME = "GST Master";

    // ---------------- CREATE TAX ----------------
    @Transactional
    public List<GstTaxMaster> createTax(String username,
                                        String mainModuleName,
                                        String subModuleName,
                                        String taxName,
                                        Long taxTypeId,
                                        Double taxPercent,
                                        String groupUnder,
                                        String printDescription,
                                        String onValueStr) {

        Object userOrAdmin = getUserOrAdminFromUsername(username);
        Company company = null;
        User createdBy = null;
        CompanyAdmin createdByAdmin = null;

        if (userOrAdmin instanceof CompanyAdmin admin) {
            company = admin.getCompany();
            createdByAdmin = admin;
        } else if (userOrAdmin instanceof User user) {
            company = user.getCompany();
            createdBy = user;
        }

        // ✅ Permission check using Action.CREATE
        if (!permissionsService.hasPermission(username, company != null ? company.getId() : null, subModuleName, Action.CREATE)) {
            throw new RuntimeException("No permission to create tax in submodule: " + subModuleName);
        }

        AppModule module = moduleRepository.findByName(mainModuleName)
                .orElseGet(() -> moduleRepository.save(AppModule.builder().name(mainModuleName).build()));

        TaxTypeMaster taxType = taxTypeMasterRepository.findById(taxTypeId)
                .orElseThrow(() -> new RuntimeException("Tax type not found: " + taxTypeId));

        OnValue onValue = null;
        if (onValueStr != null && !onValueStr.isBlank()) {
            try {
                onValue = OnValue.valueOf(onValueStr.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid OnValue value: " + onValueStr);
            }
        }

        List<GstTaxMaster> savedTaxes = new java.util.ArrayList<>();
        boolean isGST = taxType.getName().toUpperCase().contains("GST");

        if (isGST) {
            double halfTax = taxPercent / 2;
            StateCentralTax[] gstTypes = {StateCentralTax.SGST, StateCentralTax.CGST, StateCentralTax.IGST};
            double[] percents = {halfTax, halfTax, taxPercent};
            String[] suffixes = {" - SGST", " - CGST", " - IGST"};

            for (int i = 0; i < 3; i++) {
                GstTaxMaster gst = GstTaxMaster.builder()
                        .taxName(taxName + suffixes[i])
                        .taxType(taxType)
                        .taxPercent(percents[i])
                        .stateCentralTax(gstTypes[i])
                        .groupUnder(groupUnder)
                        .printDescription(printDescription)
                        .onValue(onValue)
                        .company(company)
                        .createdBy(createdBy)
                        .createdByAdmin(createdByAdmin)
                        .module(module)
                        .subModuleName(subModuleName)
                        .build();
                savedTaxes.add(gstTaxMasterRepository.save(gst));
            }
        } else {
            GstTaxMaster tax = GstTaxMaster.builder()
                    .taxName(taxName)
                    .taxType(taxType)
                    .taxPercent(taxPercent)
                    .groupUnder(groupUnder)
                    .printDescription(printDescription)
                    .onValue(onValue)
                    .company(company)
                    .createdBy(createdBy)
                    .createdByAdmin(createdByAdmin)
                    .module(module)
                    .subModuleName(subModuleName)
                    .build();
            savedTaxes.add(gstTaxMasterRepository.save(tax));
        }

        return savedTaxes;
    }

    public GstTaxMasterDTO mapToDTO(GstTaxMaster tax) {
        return new GstTaxMasterDTO(
                tax.getId(),
                tax.getTaxName(),
                tax.getTaxType() != null ? tax.getTaxType().getName() : null,
                tax.getTaxPercent(),
                tax.getStateCentralTax() != null ? tax.getStateCentralTax().name() : null,
                tax.getGroupUnder(),
                tax.getPrintDescription(),
                tax.getOnValue() != null ? tax.getOnValue().name() : null
        );
    }

    // ---------------- GET TAX BY ID ----------------
    public GstTaxMaster getTaxById(Long taxId) {
        return gstTaxMasterRepository.findById(taxId)
                .orElseThrow(() -> new RuntimeException("Tax not found: " + taxId));
    }

    // ---------------- UPDATE TAX ----------------
    public void updateTax(String username, Long taxId,
                          String taxName, Long taxTypeId, Double taxPercent,
                          StateCentralTax stateCentralTax, String groupUnder,
                          String printDescription, OnValue onValue) {

        GstTaxMaster tax = gstTaxMasterRepository.findById(taxId)
                .orElseThrow(() -> new RuntimeException("Tax not found: " + taxId));

        Company company = tax.getCompany();

        // ✅ Permission check using Action.UPDATE
        if (!permissionsService.hasPermission(username, company != null ? company.getId() : null, tax.getSubModuleName(), Action.UPDATE)) {
            throw new RuntimeException("No permission to update tax in submodule: " + tax.getSubModuleName());
        }

        TaxTypeMaster taxType = taxTypeMasterRepository.findById(taxTypeId)
                .orElseThrow(() -> new RuntimeException("Tax type not found: " + taxTypeId));

        tax.setTaxName(taxName);
        tax.setTaxType(taxType);
        tax.setTaxPercent(taxPercent);
        tax.setStateCentralTax(stateCentralTax);
        tax.setGroupUnder(groupUnder);
        tax.setPrintDescription(printDescription);
        tax.setOnValue(onValue);

        gstTaxMasterRepository.save(tax);
    }

    // ---------------- DELETE TAX ----------------
    public void deleteTax(String username, Long taxId) {
        GstTaxMaster tax = gstTaxMasterRepository.findById(taxId)
                .orElseThrow(() -> new RuntimeException("Tax not found: " + taxId));

        Company company = tax.getCompany();

        // ✅ Permission check using Action.DELETE
        if (!permissionsService.hasPermission(username, company != null ? company.getId() : null, tax.getSubModuleName(), Action.DELETE)) {
            throw new RuntimeException("No permission to delete tax in submodule: " + tax.getSubModuleName());
        }

        gstTaxMasterRepository.delete(tax);
    }

    // ---------------- GET ALL TAXES ----------------
    public Page<GstTaxMaster> getAllTaxes(String username, String search, Pageable pageable) {

        Object userOrAdmin = getUserOrAdminFromUsername(username);
        Long companyId = null;

        if (userOrAdmin instanceof CompanyAdmin admin) {
            companyId = admin.getCompany() != null ? admin.getCompany().getId() : null;
        } else if (userOrAdmin instanceof User user) {
            companyId = user.getCompany() != null ? user.getCompany().getId() : null;
        }

        // ✅ Permission check using Action.VIEW
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("No permission to view GST taxes");
        }

        boolean hasSearch = search != null && !search.isBlank();

        if (companyId != null) {
            return hasSearch
                    ? gstTaxMasterRepository.findByCompanyIdAndTaxNameContainingIgnoreCase(companyId, search, pageable)
                    : gstTaxMasterRepository.findByCompanyId(companyId, pageable);
        }

        return hasSearch
                ? gstTaxMasterRepository.findByTaxNameContainingIgnoreCase(search, pageable)
                : gstTaxMasterRepository.findAll(pageable);
    }

    // ---------------- GET GROUPS FOR DROPDOWN ----------------
    public List<AppGroupDto> getGroupsForCompany(String username) {
        Object userOrAdmin = getUserOrAdminFromUsername(username);
        Long companyId = null;

        if (userOrAdmin instanceof CompanyAdmin admin) {
            companyId = admin.getCompany() != null ? admin.getCompany().getId() : null;
        } else if (userOrAdmin instanceof User user) {
            companyId = user.getCompany() != null ? user.getCompany().getId() : null;
        }

        if (companyId == null) return List.of();

        return groupRepository.findByCompany_Id(companyId)
                .stream()
                .map(group -> new AppGroupDto(group.getId(), group.getName(), group.getSubModuleName()))
                .toList();
    }

    // ---------------- CREATE TAX TYPE ----------------
    public TaxTypeMaster createTaxType(String name) {
        if (name == null || name.isBlank()) {
            throw new RuntimeException("Tax type name cannot be empty");
        }

        if (taxTypeMasterRepository.existsByNameIgnoreCase(name.trim())) {
            throw new RuntimeException("Tax type already exists: " + name);
        }

        TaxTypeMaster taxType = TaxTypeMaster.builder()
                .name(name.trim())
                .build();

        return taxTypeMasterRepository.save(taxType);
    }

    public List<TaxTypeMaster> getAllTaxTypes() {
        return taxTypeMasterRepository.findAll();
    }

    public Page<GstTaxMasterDTO> getAllTaxesDTO(String username, String search, Pageable pageable) {
        Page<GstTaxMaster> taxesPage = getAllTaxes(username, search, pageable);
        return taxesPage.map(this::mapToDTO);
    }

    // ---------------- HELPER METHOD ----------------
    private Object getUserOrAdminFromUsername(String username) {
        return userRepository.findByUsername(username)
                .map(u -> (Object) u)
                .orElseGet(() ->
                        companyAdminRepository.findByUsername(username)
                                .map(a -> (Object) a)
                                .orElseGet(() ->
                                        superAdminTwoRepository.findByUsername(username)
                                                .orElseThrow(() -> new RuntimeException("User/Admin not found: " + username))
                                )
                );
    }
}