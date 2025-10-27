package com.myitzone.Repository;

import com.myitzone.entity.AppModule;
import com.myitzone.entity.User;
import com.myitzone.entity.UserModulePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserModulePermissionRepository extends JpaRepository<UserModulePermission, Long> {

    // Find all permissions for a user
    List<UserModulePermission> findByUser(User user);

    // Delete all permissions for a user
    void deleteAllByUser(User user);

    // Permission checks
    boolean existsByUserAndModule_NameAndCanCreate(User user, String moduleName, boolean canCreate);
    boolean existsByUserAndModule_NameAndCanUpdate(User user, String moduleName, boolean canUpdate);
    boolean existsByUserAndModule_NameAndCanDelete(User user, String moduleName, boolean canDelete);
    boolean existsByUserAndModule_NameAndCanView(User user, String moduleName, boolean canView);

    // ✅ New method to fetch permission by User and Module entity
    Optional<UserModulePermission> findByUserAndModule(User user, AppModule module);

    // Optional: existing custom query for submodule permissions
    @Query("SELECT ump FROM UserModulePermission ump " +
            "WHERE ump.user = :user AND ump.module.name = :moduleName " +
            "AND KEY(ump.subModulePermissions) = :subModuleName")
    Optional<UserModulePermission> findPermissionForUserModuleAndSubmodule(
            @Param("user") User user,
            @Param("moduleName") String moduleName,
            @Param("subModuleName") String subModuleName
    );

    List<UserModulePermission> findByUserAndModule_Name(User user, String moduleName);
}
