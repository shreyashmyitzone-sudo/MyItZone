package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GodownServiceImpl {

    private final GodownRepository godownRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;

    // ✅ Submodule name for permission checks
    private static final String SUBMODULE_NAME = "Godown Master";

    // ---------------- CREATE GODOWN ----------------
    @Transactional
    public Godown createGodown(String username, String godownName, Long companyId) {

        // ✅ Check CREATE permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.CREATE)) {
            throw new RuntimeException("You do not have permission to create godown.");
        }

        // Load Master module
        AppModule masterModule = moduleRepository.findByName("Master")
                .orElseThrow(() -> new RuntimeException("Master module not found"));

        // Load company (nullable)
        Company company = null;
        if (companyId != null) {
            company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new RuntimeException("Company not found"));
        }

        // Check uniqueness
        if (godownRepository.existsByNameAndCompany(godownName, company)) {
            throw new RuntimeException("Godown already exists for this company or globally");
        }

        // Determine creator (User or CompanyAdmin)
        Object creatorObj = getUserOrAdminFromUsername(username);
        User creator = null;
        CompanyAdmin adminCreator = null;

        if (creatorObj instanceof User u) {
            creator = u;
        } else if (creatorObj instanceof CompanyAdmin a) {
            adminCreator = a;
        }

        // Create godown
        Godown godown = new Godown();
        godown.setName(godownName);
        godown.setModule(masterModule);
        godown.setSubModuleName(SUBMODULE_NAME);
        godown.setCompany(company);

        if (creator != null) {
            godown.setCreatedBy(creator);
        } else if (adminCreator != null) {
            godown.setCreatedByAdmin(adminCreator);
        }

        godownRepository.save(godown);
        log.info("Godown '{}' created for company '{}'", godownName, company != null ? company.getName() : "GLOBAL");

        return godown;
    }

    // ---------------- UPDATE GODOWN ----------------
    @Transactional
    public Godown updateGodown(String username, Long godownId, String newName, Long companyId) {
        // ✅ Check UPDATE permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.UPDATE)) {
            throw new RuntimeException("You do not have permission to update godown.");
        }

        Godown godown = godownRepository.findById(godownId)
                .orElseThrow(() -> new RuntimeException("Godown not found"));

        godown.setName(newName);
        return godownRepository.save(godown);
    }

    // ---------------- DELETE GODOWN ----------------
    @Transactional
    public void deleteGodown(String username, Long godownId, Long companyId) {
        // ✅ Check DELETE permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.DELETE)) {
            throw new RuntimeException("You do not have permission to delete godown.");
        }

        Godown godown = godownRepository.findById(godownId)
                .orElseThrow(() -> new RuntimeException("Godown not found"));

        godownRepository.delete(godown);
        log.info("Godown '{}' deleted by '{}'", godown.getName(), username);
    }

    // ---------------- GET ALL GODOWNS ----------------
    public Page<Godown> getAllGodowns(String username, Long companyId, Pageable pageable) {

        // ✅ Check VIEW permission
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("You do not have permission to view godowns.");
        }

        Page<Godown> godownPage;

        if (companyId != null) {
            // Fetch godowns for a specific company (paged)
            godownPage = godownRepository.findByCompanyIdOrCompanyIsNull(companyId, pageable);
        } else {
            // Fetch all godowns (paged)
            godownPage = godownRepository.findAll(pageable);
        }

        return godownPage;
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

    public Company getCompanyForAdmin(String username) {
        CompanyAdmin admin = companyAdminRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin not found: " + username));

        Company company = admin.getCompany();
        if (company == null) {
            throw new RuntimeException("Company not assigned to admin: " + username);
        }

        return company;
    }
}
