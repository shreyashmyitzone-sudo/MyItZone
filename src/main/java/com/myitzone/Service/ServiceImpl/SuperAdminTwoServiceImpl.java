package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.dto.ModulePermissionDto;
import com.myitzone.dto.SubModulePermissionDto;
import com.myitzone.dto.UserRequest;
import com.myitzone.dto.UserResponse;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuperAdminTwoServiceImpl{

    private final UserRepository userRepo;
    private final CompanyRepository companyRepo;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final ModuleRepository moduleRepo;
    private final PasswordEncoder passwordEncoder;

    // ---------------- User CRUD ----------------
    public UserResponse createUserAsSA2(UserRequest request) {
        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        SuperAdminTwo sa2 = superAdminTwoRepository.findByUsername(loggedInUsername)
                .orElseThrow(() -> new RuntimeException("Logged-in SA2 not found: " + loggedInUsername));

        if (sa2.getCurrentCompanySlug() == null) {
            throw new RuntimeException("SA2 has no current company selected");
        }

        Company company = companyRepo.findByUrlSlug(sa2.getCurrentCompanySlug())
                .orElseThrow(() -> new RuntimeException("Company not found with slug: " + sa2.getCurrentCompanySlug()));

        log.info("Creating new user '{}' under company '{}'", request.getUsername(), company.getName());

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .company(company)
                .build();

        assignModulePermissions(user, request.getModulePermissions());

        userRepo.save(user);
        log.info("Created user '{}' with ID {}", user.getUsername(), user.getId());

        return mapToResponse(user);
    }

    public UserResponse updateUserAsSA2(Long userId, UserRequest request) {
        log.info("Updating user ID: {}", userId);

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        if (request.getCompanyId() != null) {
            Company company = companyRepo.findById(request.getCompanyId())
                    .orElseThrow(() -> new RuntimeException("Company not found: " + request.getCompanyId()));
            user.setCompany(company);
            log.info("Updated user's company to '{}'", company.getName());
        }

        user.clearModulePermissions();
        assignModulePermissions(user, request.getModulePermissions());
        userRepo.save(user);
        log.info("Updated user '{}' successfully", user.getUsername());

        return mapToResponse(user);
    }

    public void deleteUserAsSA2(Long userId) {
        log.info("Deleting user ID: {}", userId);
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        userRepo.delete(user);
        log.info("Deleted user '{}'", user.getUsername());
    }

    public Page<UserResponse> getAllUsers(Pageable pageable) {
        log.info("Fetching users with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<User> usersPage = userRepo.findAll(pageable);
        Page<UserResponse> responsePage = usersPage.map(this::mapToResponse);
        log.info("Total users fetched in this page: {}", responsePage.getNumberOfElements());
        return responsePage;
    }

    public UserResponse getUserById(Long userId) {
        log.info("Fetching user by ID: {}", userId);
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        log.info("Found user: {}", user.getUsername());
        return mapToResponse(user);
    }

    // ---------------- Helper ----------------
    private void assignModulePermissions(User user, List<ModulePermissionDto> modulePermissions) {
        if (modulePermissions == null) {
            log.warn("No module permissions provided for user '{}'", user.getUsername());
            return;
        }

        for (ModulePermissionDto dto : modulePermissions) {
            AppModule module = moduleRepo.findByName(dto.getMainModuleName())
                    .orElseThrow(() -> new RuntimeException("Module not found: " + dto.getMainModuleName()));

            Map<String, SubModulePermissions> subPerms = new HashMap<>();
            for (SubModulePermissionDto sDto : dto.getSubModules()) {
                SubModulePermissions subPerm = new SubModulePermissions(
                        sDto.isCanCreate(),
                        sDto.isCanUpdate(),
                        sDto.isCanDelete(),
                        sDto.isCanView(),
                        sDto.isCanExport(),
                        sDto.isCanPrint(),
                        sDto.isViewOwn()
                );
                subPerms.put(sDto.getSubModuleName(), subPerm);
            }

            UserModulePermission perm = UserModulePermission.builder()
                    .user(user)
                    .module(module)
                    .subModulePermissions(subPerms)
                    .canCreate(dto.isCanCreate())
                    .canUpdate(dto.isCanUpdate())
                    .canDelete(dto.isCanDelete())
                    .canView(dto.isCanView())
                    .canExport(dto.isCanExport())
                    .canPrint(dto.isCanPrint())
                    .viewOwn(dto.isViewOwn())
                    .build();

            user.addModulePermission(perm);
            log.info("Assigned module permission '{}' to user '{}'", module.getName(), user.getUsername());
        }
    }

    private UserResponse mapToResponse(User user) {
        List<ModulePermissionDto> perms = user.getModulePermissions().stream()
                .map(perm -> {
                    List<SubModulePermissionDto> subDtos = perm.getSubModulePermissions().entrySet().stream()
                            .map(entry -> {
                                SubModulePermissions subPerm = entry.getValue();
                                return SubModulePermissionDto.builder()
                                        .subModuleName(entry.getKey())
                                        .canCreate(subPerm.isCanCreate())
                                        .canUpdate(subPerm.isCanUpdate())
                                        .canDelete(subPerm.isCanDelete())
                                        .canView(subPerm.isCanView())
                                        .canExport(subPerm.isCanExport())
                                        .canPrint(subPerm.isCanPrint())
                                        .viewOwn(subPerm.isViewOwn())
                                        .build();
                            })
                            .toList();

                    return ModulePermissionDto.builder()
                            .mainModuleName(perm.getModule().getName())
                            .subModules(subDtos)
                            .build();
                })
                .toList();

        Long companyId = user.getCompany() != null ? user.getCompany().getId() : null;
        String companyName = user.getCompany() != null ? user.getCompany().getName() : null;

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .companyId(companyId)
                .companyName(companyName)
                .modulePermissions(perms)
                .build();
    }
}
