package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionsService {

    private final EnquiryRepository enquiryRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final CompanyAdminRightsOverrideRepository companyAdminRightsOverrideRepository;
    private final UserRightsOverrideRepository userRightsOverrideRepository;

    public enum Action {
        CREATE, UPDATE, DELETE, VIEW
    }

    // ---------------- Permission resolution ----------------

    public boolean hasPermission(String username, Long companyId, String subModuleName, Action action) {
        Object actor = resolveActor(username);
        Role role = getRole(actor);

        // SA1 full rights
        if (role == Role.SUPER_ADMIN_ONE) return true;

        // SA2 full rights
        if (role == Role.SUPER_ADMIN_TWO) return true;

        // Company Admin
        if (role == Role.COMPANY_ADMIN) {
            CompanyAdmin admin = (CompanyAdmin) actor;

            // find latest approved enquiry for company
            Enquiry approved = findLatestApprovedEnquiryForCompany(admin.getCompany());
            if (approved == null) {
                log.warn("No approved enquiry found for company: {}",
                        admin.getCompany() == null ? "null" : admin.getCompany().getName());
                return false;
            }

            boolean purchased = approved.getSelectedSubModules().stream()
                    .anyMatch(s -> s.getName().equalsIgnoreCase(subModuleName));

            if (!purchased) return false;

            // Check SA2 override for this admin+submodule
            Optional<CompanyAdminRightsOverride> overrideOpt =
                    companyAdminRightsOverrideRepository.findByCompanyAdminIdAndSubModuleName(admin.getId(), subModuleName);

            if (overrideOpt.isPresent()) {
                CompanyAdminRightsOverride override = overrideOpt.get();
                return switch (action) {
                    case CREATE -> override.isCanCreate();
                    case UPDATE -> override.isCanUpdate();
                    case DELETE -> override.isCanDelete();
                    case VIEW -> override.isCanView();
                };
            }

            // Default: if purchased, company admin has full rights on that submodule
            return true;
        }

        // Normal User
        if (role == Role.USER) {
            User user = (User) actor;

            // 1) Check user's own module permission (UserModulePermission map)
            boolean allowed = user.getModulePermissions().stream()
                    .filter(mp -> mp.getModule() != null) // defensive
                    .anyMatch(mp -> {
                        SubModulePermissions subPerm = mp.getSubModulePermissions().get(subModuleName);
                        if (subPerm == null) return false;
                        return checkActionFromPermissionSet(subPerm, action);
                    });

            // 2) Check UserRightsOverride for this user+submodule
            Optional<UserRightsOverride> userOverride =
                    userRightsOverrideRepository.findByUserIdAndSubModuleName(user.getId(), subModuleName);

            if (userOverride.isPresent()) {
                UserRightsOverride override = userOverride.get();
                return switch (action) {
                    case CREATE -> override.isCanCreate();
                    case UPDATE -> override.isCanUpdate();
                    case DELETE -> override.isCanDelete();
                    case VIEW -> override.isCanView();
                };
            }

            return allowed;
        }

        // Representative: restrict to view-only of enquiry pages
        if (role == Role.COMPANY_REPRESENTATIVE) {
            return action == Action.VIEW;
        }

        return false;
    }

    private boolean checkActionFromAdminOverride(CompanyAdminRightsOverride override, Action action) {
        return switch (action) {
            case CREATE -> override.isCanCreate();
            case UPDATE -> override.isCanUpdate();
            case DELETE -> override.isCanDelete();
            case VIEW -> override.isCanView();
        };
    }

    private boolean checkActionFromPermissionSet(SubModulePermissions p, Action action) {
        return switch (action) {
            case CREATE -> p.isCanCreate();
            case UPDATE -> p.isCanUpdate();
            case DELETE -> p.isCanDelete();
            case VIEW -> p.isCanView();
        };
    }

    private boolean checkActionFromPermissionSet(PermissionSet p, Action action) {
        return switch (action) {
            case CREATE -> p.isCanCreate();
            case UPDATE -> p.isCanUpdate();
            case DELETE -> p.isCanDelete();
            case VIEW -> p.isCanView();
        };
    }

    // ---------------- Enquiry helpers ----------------

    /**
     * Finds the latest approved enquiry for the company (or null).
     */
    public Enquiry findLatestApprovedEnquiryForCompany(Company company) {
        if (company == null) return null;
        return enquiryRepository.findFirstByCompany_IdOrderByCreatedAtDesc(company.getId())
                .filter(e -> e.getStatus() == EnquiryStatus.APPROVED)
                .orElse(null);
    }

    // ---------------- Assignment moved from CompanyServiceImpl ----------------

    /**
     * Assign permissions (persist CompanyModulePermission + CompanySubModulePermission) based on Enquiry.
     * This method keeps backward compatibility with existing tables if you still want to store permissions.
     */
    private Object resolveActor(String username) {
        return userRepository.findByUsername(username)
                .map(u -> (Object) u)
                .orElseGet(() ->
                        companyAdminRepository.findByUsername(username)
                                .map(a -> (Object) a)
                                .orElseGet(() ->
                                        superAdminTwoRepository.findByUsername(username)
                                                .orElseThrow(() -> new RuntimeException("Actor not found: " + username))
                                )
                );
    }

    private Role getRole(Object actor) {
        if (actor instanceof User u) return u.getRole();
        if (actor instanceof CompanyAdmin a) return a.getRole();
        if (actor instanceof SuperAdminTwo s) return s.getRole();
        return null;
    }

    // Check if user can perform an action
    public boolean canPerformAction(Long userId, String moduleName, String subModuleName, String action) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        return user.getModulePermissions().stream()
                .filter(m -> m.getModule().getName().equalsIgnoreCase(moduleName))
                .findFirst()
                .map(perm -> {
                    SubModulePermissions smp = perm.getSubModulePermissions().get(subModuleName);
                    if (smp == null) return false;

                    return switch (action.toLowerCase()) {
                        case "create" -> smp.isCanCreate();
                        case "update" -> smp.isCanUpdate();
                        case "delete" -> smp.isCanDelete();
                        case "view"   -> smp.isCanView();
                        default      -> false;
                    };
                }).orElse(false);
    }

    @Transactional
    public void restrictCompanyAdminUserRights(Long companyAdminId, Map<String, Boolean> userRights) {
        CompanyAdmin admin = companyAdminRepository.findById(companyAdminId)
                .orElseThrow(() -> new RuntimeException("Company Admin not found"));

        admin.setCanCreateUsers(userRights.getOrDefault("create", false));
        admin.setCanUpdateUsers(userRights.getOrDefault("update", false));
        admin.setCanDeleteUsers(userRights.getOrDefault("delete", false));
        admin.setCanViewUsers(userRights.getOrDefault("view", false));

        companyAdminRepository.save(admin);
    }
}
