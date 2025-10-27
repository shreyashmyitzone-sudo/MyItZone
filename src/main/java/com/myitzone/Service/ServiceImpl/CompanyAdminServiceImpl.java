package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.CompanyAdminRepository;
import com.myitzone.Repository.ModuleRepository;
import com.myitzone.Repository.SubModuleRepository;
import com.myitzone.Repository.UserRepository;
import com.myitzone.Service.CompanyAdminService;
import com.myitzone.dto.*;
import com.myitzone.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyAdminServiceImpl implements CompanyAdminService {

    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModuleRepository moduleRepository;
    private final SubModuleRepository subModuleRepository;

    // ---------------- Helper Methods ----------------
    private CompanyAdmin getAdmin(String username) {
        return companyAdminRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
    }

    private void checkPermission(CompanyAdmin admin, boolean permission, String message) {
        if (!admin.isHasFullRights() && !permission) {
            throw new RuntimeException(message);
        }
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ---------------- 1️⃣ Create User ----------------
    @Override
    @Transactional
    public UserResponse createUser(String adminUsername, UserRequest request) {
        CompanyAdmin admin = getAdmin(adminUsername);
        checkPermission(admin, admin.isCanCreateUsers(), "You do not have permission to create users");

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .company(admin.getCompany())
                .build();

        userRepository.save(user);
        assignModulePermissionsFlexible(user, request.getModulePermissions());

        return mapToResponse(user);
    }

    // ---------------- 2️⃣ Update User ----------------
    @Override
    @Transactional
    public UserResponse updateUser(String adminUsername, Long userId, UserRequest request) {
        CompanyAdmin admin = getAdmin(adminUsername);
        checkPermission(admin, admin.isCanUpdateUsers(), "You do not have permission to update users");

        User user = getUser(userId);

        if (!user.getCompany().getId().equals(admin.getCompany().getId())) {
            throw new RuntimeException("Cannot update user from another company");
        }

        // ---------------- Update username safely ----------------
        if (request.getUsername() != null && !request.getUsername().isEmpty()
                && !request.getUsername().equals(user.getUsername())) {
            // Check if the new username already exists in DB
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new RuntimeException("Username already exists: " + request.getUsername());
            }
            user.setUsername(request.getUsername());
        }

        // ---------------- Update password if provided ----------------
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // ---------------- Update role if provided ----------------
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        // ---------------- Clear old permissions ----------------
        user.clearModulePermissions();

        // ---------------- Assign new permissions ----------------
        if (request.getModulePermissions() != null && !request.getModulePermissions().isEmpty()) {
            assignModulePermissionsFlexible(user, request.getModulePermissions());
        }

        // ---------------- Save updated user ----------------
        userRepository.save(user);

        return mapToResponse(user);
    }

    // ---------------- 3️⃣ Delete User ----------------
    @Override
    @Transactional
    public void deleteUser(String adminUsername, Long userId) {
        CompanyAdmin admin = getAdmin(adminUsername);
        checkPermission(admin, admin.isCanDeleteUsers(), "You do not have permission to delete users");

        User user = getUser(userId);

        if (!user.getCompany().getId().equals(admin.getCompany().getId())) {
            throw new RuntimeException("Cannot delete user from another company");
        }

        userRepository.delete(user);
    }

    // ---------------- 4️⃣ List Users ----------------
    @Override
    public Page<UserResponse> listUsers(String adminUsername, Pageable pageable) {
        return listUsers(adminUsername, pageable, null);
    }

    @Override
    public Page<UserResponse> listUsers(String adminUsername, Pageable pageable, String search) {
        CompanyAdmin admin = getAdmin(adminUsername);
        checkPermission(admin, admin.isCanViewUsers(), "You do not have permission to view users");

        Page<User> usersPage;
        if (search == null || search.isEmpty()) {
            usersPage = userRepository.findByCompany(admin.getCompany(), pageable);
        } else {
            usersPage = userRepository.searchByCompanyAndUsername(admin.getCompany(), search, pageable);
        }

        return usersPage.map(this::mapToResponse);
    }

    // ---------------- 5️⃣ Flexible Assign Module Permissions ----------------
    private void assignModulePermissionsFlexible(User user, List<ModulePermissionDto> modulePermissions) {
        if (modulePermissions == null) return;

        for (ModulePermissionDto dto : modulePermissions) {
            AppModule module = moduleRepository.findByName(dto.getMainModuleName())
                    .orElseThrow(() -> new RuntimeException("Module not found: " + dto.getMainModuleName()));

            Map<String, SubModulePermissions> subPerms = new HashMap<>();

            for (SubModulePermissionDto sDto : dto.getSubModules()) {
                SubModule subModule = subModuleRepository.findByName(sDto.getSubModuleName())
                        .orElseThrow(() -> new RuntimeException("Submodule not found: " + sDto.getSubModuleName()));

                if (!subModule.getParentModule().getId().equals(module.getId())) {
                    throw new RuntimeException("Invalid submodule '" + sDto.getSubModuleName() +
                            "' under module '" + dto.getMainModuleName() + "'");
                }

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

            if (!subPerms.isEmpty()) {
                UserModulePermission perm = UserModulePermission.builder()
                        .user(user)
                        .module(module)
                        .subModulePermissions(subPerms)
                        .build();
                user.addModulePermission(perm);
            }
        }
    }

    // ---------------- 6️⃣ Map to Response ----------------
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

                    List<String> subModuleNames = subDtos.stream()
                            .map(SubModulePermissionDto::getSubModuleName)
                            .toList();

                    return ModulePermissionDto.builder()
                            .mainModuleName(perm.getModule().getName())
                            .subModules(subDtos)
                            .subModuleNames(subModuleNames)
                            .canCreate(subDtos.stream().anyMatch(SubModulePermissionDto::isCanCreate))
                            .canUpdate(subDtos.stream().anyMatch(SubModulePermissionDto::isCanUpdate))
                            .canDelete(subDtos.stream().anyMatch(SubModulePermissionDto::isCanDelete))
                            .canView(subDtos.stream().anyMatch(SubModulePermissionDto::isCanView))
                            .canExport(subDtos.stream().anyMatch(SubModulePermissionDto::isCanExport))
                            .canPrint(subDtos.stream().anyMatch(SubModulePermissionDto::isCanPrint))
                            .viewOwn(subDtos.stream().anyMatch(SubModulePermissionDto::isViewOwn))
                            .build();
                })
                .toList();

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .companyId(user.getCompany().getId())
                .companyName(user.getCompany().getName())
                .modulePermissions(perms)
                .build();
    }

    // ---------------- 7️⃣ Admin Rights ----------------
    public CompanyAdminResponse getCompanyAdminRights(Long adminId) {
        CompanyAdmin admin = companyAdminRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Company Admin not found"));

        return CompanyAdminResponse.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .email(admin.getEmail())
                .companyId(admin.getCompany().getId())
                .companyName(admin.getCompany().getName())
                .canCreate(admin.isCanCreateUsers())
                .canUpdate(admin.isCanUpdateUsers())
                .canDelete(admin.isCanDeleteUsers())
                .canView(admin.isCanViewUsers())
                .build();
    }

    public List<CompanyAdminResponse> getAllCompanyAdmins() {
        return companyAdminRepository.findAll().stream()
                .map(admin -> CompanyAdminResponse.builder()
                        .id(admin.getId())
                        .companySlug(admin.getCompany().getUrlSlug())
                        .username(admin.getUsername())
                        .email(admin.getEmail())
                        .companyId(admin.getCompany().getId())
                        .companyName(admin.getCompany().getName())
                        .canCreate(admin.isCanCreateUsers())
                        .canUpdate(admin.isCanUpdateUsers())
                        .canDelete(admin.isCanDeleteUsers())
                        .canView(admin.isCanViewUsers())
                        .build())
                .collect(Collectors.toList());
    }
}
