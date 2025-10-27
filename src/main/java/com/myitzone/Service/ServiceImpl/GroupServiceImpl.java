package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.dto.GroupResponseDto;
import com.myitzone.entity.AppGroup;
import com.myitzone.entity.User;
import com.myitzone.entity.CompanyAdmin;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GroupServiceImpl {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;

    // ✅ Submodule name for permission checks
    private static final String SUBMODULE_NAME = "Accounts Group Master";

    // ---------------- CREATE GROUP ----------------
    @Transactional
    public AppGroup createGroup(String username, String mainModuleName, String subModuleName, String groupName) {

        // Use correct submodule for permission check
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.CREATE)) {
            throw new RuntimeException("No permission to create group in this submodule.");
        }

        Object creator = getUserOrAdminFromUsername(username);

        // Check if group already exists
        Optional<AppGroup> existingGroup = groupRepository.findFirstByNameAndSubModuleName(groupName, SUBMODULE_NAME);
        if (existingGroup.isPresent()) return existingGroup.get();

        // Create group
        AppGroup group = AppGroup.builder()
                .name(groupName)
                .subModuleName(SUBMODULE_NAME)
                .createdBy(creator instanceof User ? (User) creator : null)
                .createdByAdmin(creator instanceof CompanyAdmin ? (CompanyAdmin) creator : null)
                .build();

        return groupRepository.save(group);
    }

    // ---------------- UPDATE GROUP ----------------
    @Transactional
    public AppGroup updateGroup(String username, Long groupId, String newName) {

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.UPDATE)) {
            throw new RuntimeException("No permission to update group in this submodule.");
        }

        AppGroup group = getGroupById(groupId);
        group.setName(newName);
        return groupRepository.save(group);
    }

    // ---------------- DELETE GROUP ----------------
    @Transactional
    public void deleteGroup(String username, Long groupId) {

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.DELETE)) {
            throw new RuntimeException("No permission to delete group in this submodule.");
        }

        AppGroup group = getGroupById(groupId);
        groupRepository.delete(group);
    }

    // ---------------- GET ALL GROUPS ----------------
    public Page<GroupResponseDto> getAllGroups(String username, Pageable pageable, String search) {

        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, PermissionsService.Action.VIEW)) {
            throw new RuntimeException("No permission to view groups.");
        }

        Page<AppGroup> groups = (search == null || search.isEmpty())
                ? groupRepository.findAll(pageable)
                : groupRepository.findByNameContainingIgnoreCase(search, pageable);

        return groups.map(g -> new GroupResponseDto(g.getId(), g.getName(), g.getSubModuleName()));
    }

    // ---------------- GET GROUP BY ID ----------------
    public AppGroup getGroupById(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
    }

    // ---------------- HELPER: Get User/Admin ----------------
    private Object getUserOrAdminFromUsername(String username) {
        return userRepository.findByUsername(username)
                .map(u -> (Object) u)
                .or(() -> companyAdminRepository.findByUsername(username).map(a -> (Object) a))
                .or(() -> superAdminTwoRepository.findByUsername(username).map(sa2 -> (Object) sa2))
                .orElseThrow(() -> new RuntimeException("User/Admin not found: " + username));
    }
}
