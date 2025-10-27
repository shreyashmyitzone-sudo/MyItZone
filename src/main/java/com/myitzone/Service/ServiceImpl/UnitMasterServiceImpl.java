package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.dto.UnitMasterDTO;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnitMasterServiceImpl {

    private final UnitMasterRepository unitMasterRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;

    private static final String SUBMODULE_NAME = "Unit Master";

    // ---------------- CREATE UNIT ----------------
    @Transactional
    public UnitMaster createUnit(String username, String mainModuleName, String subModuleName,
                                 String unitName, String gstUom, String description) {

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.CREATE)) {
            throw new RuntimeException("You do not have permission to create unit.");
        }

        AppModule module = moduleRepository.findByName(mainModuleName)
                .orElseGet(() -> moduleRepository.save(AppModule.builder().name(mainModuleName).build()));

        Optional<UnitMaster> existing = unitMasterRepository
                .findFirstByUnitNameAndModuleAndSubModuleName(unitName, module, subModuleName);

        if (existing.isPresent()) return existing.get();

        Object creatorObj = getUserOrAdminFromUsername(username);
        User creator = null;
        CompanyAdmin adminCreator = null;
        Company company = null;

        if (creatorObj instanceof User u) {
            creator = u;
            company = u.getCompany();
        } else if (creatorObj instanceof CompanyAdmin a) {
            adminCreator = a;
            company = a.getCompany();
        }

        UnitMaster unit = UnitMaster.builder()
                .unitName(unitName)
                .gstUom(gstUom)
                .description(description)
                .module(module)
                .subModuleName(subModuleName)
                .createdBy(creator)
                .createdByAdmin(adminCreator)
                .company(company)
                .build();

        unitMasterRepository.save(unit);
        log.info("Unit '{}' created by '{}'", unitName, username);
        return unit;
    }

    // ---------------- UPDATE UNIT ----------------
    @Transactional
    public UnitMaster updateUnit(String username, Long unitId, String unitName,
                                 String gstUom, String description) {

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.UPDATE)) {
            throw new RuntimeException("You do not have permission to update unit.");
        }

        UnitMaster unit = unitMasterRepository.findById(unitId)
                .orElseThrow(() -> new RuntimeException("Unit not found"));

        unit.setUnitName(unitName);
        unit.setGstUom(gstUom);
        unit.setDescription(description);

        unitMasterRepository.save(unit);
        log.info("Unit '{}' updated by '{}'", unitName, username);
        return unit;
    }

    // ---------------- DELETE UNIT ----------------
    @Transactional
    public void deleteUnit(String username, Long unitId) {

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.DELETE)) {
            throw new RuntimeException("You do not have permission to delete unit.");
        }

        UnitMaster unit = unitMasterRepository.findById(unitId)
                .orElseThrow(() -> new RuntimeException("Unit not found"));

        unitMasterRepository.delete(unit);
        log.info("Unit '{}' deleted by '{}'", unit.getUnitName(), username);
    }

    // ---------------- GET ALL UNITS ----------------
    public Page<UnitMasterDTO> getAllUnits(String username, Pageable pageable) {

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("You do not have permission to view units.");
        }

        Page<UnitMaster> units = unitMasterRepository.findAll(pageable);

        return units.map(unit -> new UnitMasterDTO(
                unit.getId(),
                unit.getUnitName(),
                unit.getGstUom(),
                unit.getDescription()
        ));
    }

    // ---------------- HELPER METHODS ----------------
    public Object getUserOrAdminFromUsername(String username) {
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
