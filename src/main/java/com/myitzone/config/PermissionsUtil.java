package com.myitzone.config;

import com.myitzone.entity.SubModulePermissions;
import com.myitzone.entity.User;
import com.myitzone.entity.UserModulePermission;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PermissionsUtil {

    /**
     * Merge company-admin permissions with SA2 restrictions.
     * SA2 restrictions take precedence (cannot enable a permission if SA2 restricts it)
     */
    public static Map<String, Map<String, Map<String, Boolean>>> mergePermissions(
            User user,
            Map<String, Map<String, Map<String, Boolean>>> sa2Restrictions) {

        Map<String, Map<String, Map<String, Boolean>>> merged = new HashMap<>();

        List<UserModulePermission> modulePermissions = user.getModulePermissions();
        if (modulePermissions == null) return sa2Restrictions != null ? sa2Restrictions : merged;

        for (UserModulePermission modulePerm : modulePermissions) {
            String mainModule = modulePerm.getModuleName();
            Map<String, Map<String, Boolean>> subModulesMap = new HashMap<>();

            Map<String, SubModulePermissions> subModules = modulePerm.getSubModulePermissions();
            if (subModules != null) {
                for (Map.Entry<String, SubModulePermissions> entry : subModules.entrySet()) {
                    String subModuleName = entry.getKey();
                    SubModulePermissions subPerm = entry.getValue();

                    Map<String, Boolean> permissions = new HashMap<>();
                    permissions.put("canCreate", subPerm.isCanCreate());
                    permissions.put("canUpdate", subPerm.isCanUpdate());
                    permissions.put("canDelete", subPerm.isCanDelete());
                    permissions.put("canView", subPerm.isCanView());
                    permissions.put("canExport", subPerm.isCanExport());
                    permissions.put("canPrint", subPerm.isCanPrint());
                    permissions.put("viewOwn", subPerm.isViewOwn());

                    // Apply SA2 restrictions if present
                    if (sa2Restrictions != null
                            && sa2Restrictions.containsKey(mainModule)
                            && sa2Restrictions.get(mainModule).containsKey(subModuleName)) {

                        Map<String, Boolean> sa2Perm = sa2Restrictions.get(mainModule).get(subModuleName);

                        for (String key : sa2Perm.keySet()) {
                            // Enforce SA2 restriction
                            if (sa2Perm.get(key) != null && !sa2Perm.get(key)) {
                                permissions.put(key, false);
                            }
                        }
                    }

                    subModulesMap.put(subModuleName, permissions);
                }
            }

            merged.put(mainModule, subModulesMap);
        }

        // Update user's currentUserRestrictions
        user.setCurrentUserRestrictions(merged);

        return merged;
    }
}
