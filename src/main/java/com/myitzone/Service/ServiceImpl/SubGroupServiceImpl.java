package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.dto.ApiResponse;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubGroupServiceImpl{

    private final SubGroupRepository subGroupRepository;
    private final GroupRepository groupRepository;
    private final SubModuleRepository subModuleRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;

    // ✅ Submodule name for permission checks
    private static final String SUBMODULE_NAME = "Accounts SubGroup Master";

    // ---------------- CREATE SUBGROUP ----------------
    @Transactional
    public ApiResponse<SubGroup> createSubGroup(String username, Long groupId, String moduleName, String subGroupName) {

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.CREATE)) {
            return ApiResponse.<SubGroup>builder()
                    .success(false)
                    .message("You do not have permission to create subgroup.")
                    .build();
        }

        // Fetch the parent Group
        AppGroup appGroup = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        // Get creator (User or CompanyAdmin)
        Object userOrAdmin = getUserOrAdminFromUsername(username);

        // Check if SubGroup already exists
        Optional<SubGroup> existingSubGroup = subGroupRepository.findFirstByNameAndAppGroup(subGroupName, appGroup);
        if (existingSubGroup.isPresent()) {
            return ApiResponse.<SubGroup>builder()
                    .success(false)
                    .message("SubGroup already exists with name: " + subGroupName)
                    .build();
        }

        // Create new SubGroup
        SubGroup subGroup = SubGroup.builder()
                .name(subGroupName)
                .appGroup(appGroup)
                .createdBy(userOrAdmin instanceof User ? (User) userOrAdmin : null)
                .createdByAdmin(userOrAdmin instanceof CompanyAdmin ? (CompanyAdmin) userOrAdmin : null)
                .build();

        subGroupRepository.save(subGroup);

        return ApiResponse.<SubGroup>builder()
                .success(true)
                .message("SubGroup created successfully")
                .data(subGroup)
                .build();
    }

    // ---------------- GET SUBGROUPS BY GROUP ----------------
    public Page<SubGroup> getSubGroups(Long groupId, Pageable pageable, String search) {
        AppGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        if (search == null || search.isEmpty()) {
            return subGroupRepository.findByAppGroup(group, pageable);
        } else {
            return subGroupRepository.findByAppGroupAndNameContainingIgnoreCase(group, search, pageable);
        }
    }

    // ---------------- UPDATE SUBGROUP ----------------
    @Transactional
    public SubGroup updateSubGroup(String username, Long subGroupId, String newName) {

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.UPDATE)) {
            throw new RuntimeException("You do not have permission to update subgroup.");
        }

        SubGroup subGroup = getSubGroupById(subGroupId);
        subGroup.setName(newName);

        return subGroupRepository.save(subGroup);
    }

    // ---------------- DELETE SUBGROUP ----------------
    @Transactional
    public void deleteSubGroup(String username, Long subGroupId) {

        // ✅ Permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.DELETE)) {
            throw new RuntimeException("You do not have permission to delete subgroup.");
        }

        SubGroup subGroup = getSubGroupById(subGroupId);
        subGroupRepository.delete(subGroup);
    }

    // ---------------- GET SUBGROUP BY ID ----------------
    public SubGroup getSubGroupById(Long subGroupId) {
        return subGroupRepository.findById(subGroupId)
                .orElseThrow(() -> new RuntimeException("SubGroup not found"));
    }

    // ---------------- HELPER ----------------
    private Object getUserOrAdminFromUsername(String username) {
        return userRepository.findByUsername(username)
                .<Object>map(u -> u)
                .orElseGet(() ->
                        companyAdminRepository.findByUsername(username)
                                .<Object>map(a -> a)
                                .orElseGet(() ->
                                        superAdminTwoRepository.findByUsername(username)
                                                .orElseThrow(() -> new RuntimeException("User/Admin not found: " + username))
                                )
                );
    }
}
