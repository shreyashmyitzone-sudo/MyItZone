package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.dto.OtherAccountDto;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtherAccountServiceImpl {

    private final OtherAccountRepository otherAccountRepository;
    private final GroupRepository groupRepository;
    private final SubGroupRepository subGroupRepository;
    private final PermissionsService permissionsService;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;

    private static final String SUBMODULE_NAME = "Other Account Master";

    // ---------------- CREATE ----------------
    @Transactional
    public OtherAccount createOtherAccount(String username, String name, Long groupId, Long subGroupId,
                                           String description, Long companyId) {

        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.CREATE)) {
            throw new RuntimeException("You do not have permission to create Other Account.");
        }

        AppGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        SubGroup subGroup = subGroupRepository.findById(subGroupId)
                .orElseThrow(() -> new RuntimeException("SubGroup not found"));

        if (otherAccountRepository.findFirstByNameAndGroupAndSubGroup(name, group, subGroup).isPresent()) {
            throw new RuntimeException("Other Account already exists under this group/subgroup");
        }

        Object creator = getUserOrAdminFromUsername(username);
        User user = (creator instanceof User u) ? u : null;
        CompanyAdmin admin = (creator instanceof CompanyAdmin a) ? a : null;

        OtherAccount otherAccount = OtherAccount.builder()
                .name(name)
                .group(group)
                .subGroup(subGroup)
                .description(description)
                .createdBy(user)
                .createdByAdmin(admin)
                .build();

        return otherAccountRepository.save(otherAccount);
    }

    // ---------------- UPDATE ----------------
    @Transactional
    public OtherAccount updateOtherAccount(String username, Long id, String name, Long groupId,
                                           Long subGroupId, String description, Long companyId) {

        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.UPDATE)) {
            throw new RuntimeException("You do not have permission to update Other Account.");
        }

        OtherAccount account = otherAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Other Account not found"));

        account.setName(name);
        account.setDescription(description);
        account.setGroup(groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found")));
        account.setSubGroup(subGroupRepository.findById(subGroupId)
                .orElseThrow(() -> new RuntimeException("SubGroup not found")));

        return otherAccountRepository.save(account);
    }

    // ---------------- DELETE ----------------
    @Transactional
    public void deleteOtherAccount(String username, Long id, Long companyId) {
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.DELETE)) {
            throw new RuntimeException("You do not have permission to delete Other Account.");
        }

        OtherAccount account = otherAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Other Account not found"));
        otherAccountRepository.delete(account);
    }

    // ---------------- GET ALL ----------------
    public List<OtherAccountDto> getAllOtherAccounts(String username, Long companyId) {
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("You do not have permission to view Other Accounts.");
        }

        List<OtherAccount> accounts = otherAccountRepository.findAll();
        return accounts.stream().map(this::mapToDto).toList();
    }

    // ---------------- DTO MAPPER ----------------
    public OtherAccountDto mapToDto(OtherAccount account) {
        return new OtherAccountDto(
                account.getId(),
                account.getName(),
                account.getGroup() != null ? account.getGroup().getId() : null,
                account.getGroup() != null ? account.getGroup().getName() : null,
                account.getSubGroup() != null ? account.getSubGroup().getId() : null,
                account.getSubGroup() != null ? account.getSubGroup().getName() : null,
                account.getDescription()
        );
    }

    // ---------------- HELPER ----------------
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
