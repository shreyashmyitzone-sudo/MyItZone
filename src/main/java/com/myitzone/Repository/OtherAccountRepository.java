package com.myitzone.Repository;

import com.myitzone.entity.AppGroup;
import com.myitzone.entity.OtherAccount;
import com.myitzone.entity.SubGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OtherAccountRepository extends JpaRepository<OtherAccount, Long> {

    // Find all OtherAccounts by group entity
    List<OtherAccount> findByGroup(AppGroup group);

    // Find first OtherAccount by name, group, and subGroup
    Optional<OtherAccount> findFirstByNameAndGroupAndSubGroup(String name, AppGroup group, SubGroup subGroup);

    // Check existence by name, group, and subGroup
    boolean existsByNameAndGroupAndSubGroup(String name, AppGroup group, SubGroup subGroup);
}
