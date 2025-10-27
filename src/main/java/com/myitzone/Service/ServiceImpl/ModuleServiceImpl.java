package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.ModuleRepository;
import com.myitzone.Repository.SubModuleRepository;
import com.myitzone.Repository.PackageRepository;
import com.myitzone.Repository.UserModulePermissionRepository;
import com.myitzone.Service.ModuleService;
import com.myitzone.dto.ModuleRequest;
import com.myitzone.entity.AppModule;
import com.myitzone.entity.SubModule;
import com.myitzone.entity.User;
import com.myitzone.entity.UserModulePermission;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ModuleServiceImpl implements ModuleService {

    private final ModuleRepository moduleRepository;
    private final SubModuleRepository subModuleRepository;
    private final PackageRepository packageRepository;

    public ModuleServiceImpl(ModuleRepository moduleRepository,
                             SubModuleRepository subModuleRepository,
                             PackageRepository packageRepository) {
        this.moduleRepository = moduleRepository;
        this.subModuleRepository = subModuleRepository;
        this.packageRepository = packageRepository;
    }

    // ------------------ Create Module / SubModule ------------------
    @Override
    public String createModule(ModuleRequest req) {
        log.info("Request received: {}", req);

        // ------------------ Main Module ------------------
        if (req.getParentModuleName() == null || req.getParentModuleName().trim().isEmpty()) {
            if (req.getMainModuleName() == null || req.getMainModuleName().trim().isEmpty()) {
                log.error("Main module name missing");
                return "Error: Main module name is required";
            }

            log.info("Creating Main Module: {}", req.getMainModuleName());
            if (moduleRepository.existsByName(req.getMainModuleName().trim())) {
                log.warn("Module already exists: {}", req.getMainModuleName());
                return "Error: Module already exists";
            }

            AppModule module = new AppModule();
            module.setName(req.getMainModuleName().trim());
            moduleRepository.save(module);
            log.info("Main Module saved: {}", module);
            return "Main module created successfully";
        }

        // ------------------ SubModule ------------------
        if (req.getSubModuleNames() == null || req.getSubModuleNames().isEmpty()) {
            log.error("SubModule name(s) missing");
            return "Error: SubModule name(s) required";
        }

        Optional<AppModule> optionalParent = moduleRepository.findFirstByNameIgnoreCase(req.getParentModuleName().trim());
        if (optionalParent.isEmpty()) {
            log.error("Parent module not found: {}", req.getParentModuleName());
            return "Error: Parent module not found";
        }

        AppModule parent = optionalParent.get();
        log.info("Parent module found: {}", parent);

        int createdCount = 0;
        for (String name : req.getSubModuleNames()) {
            if (!subModuleRepository.existsByNameAndParentModule(name.trim(), parent)) {
                SubModule subModule = new SubModule();
                subModule.setName(name.trim());
                subModule.setParentModule(parent);

                // ------------------ Set master flag ------------------
                if ("Master".equalsIgnoreCase(parent.getName())) {
                    subModule.setMaster(true);
                } else {
                    subModule.setMaster(false);
                }

                subModuleRepository.save(subModule);
                log.info("SubModule created: {} under Parent: {}", subModule, parent);
                createdCount++;
            } else {
                log.warn("SubModule already exists: {} under Parent: {}", name, parent.getName());
            }
        }

        return createdCount + " SubModule(s) created successfully under '" + parent.getName() + "'";
    }
    // ------------------ List All Modules ------------------
    @Override
    public Page<AppModule> getAllModules(String search, Pageable pageable) {
        if (search == null || search.isBlank()) {
            // No search → return all modules paginated
            return moduleRepository.findAll(pageable);
        } else {
            // Search by module name (case-insensitive) → paginated
            return moduleRepository.findByNameContainingIgnoreCase(search, pageable);
        }
    }

    // ------------------ Edit Module ------------------
    public String editModule(Long moduleId, String newName) {
        AppModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));
        if (moduleRepository.existsByName(newName)) {
            throw new RuntimeException("Module with this name already exists");
        }
        module.setName(newName);
        moduleRepository.save(module);
        return "Module updated successfully";
    }

    // ------------------ Delete Module (with submodules) ------------------
    @Transactional
    public String deleteModule(Long moduleId) {
        AppModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        // Delete all submodules safely
        List<SubModule> subModules = subModuleRepository.findByParentModule(module);
        for (SubModule subModule : subModules) {
            deleteSubModule(subModule.getId());
        }

        moduleRepository.delete(module);
        return "Module and its submodules deleted successfully";
    }

    // ------------------ Edit SubModule ------------------
    public String editSubModule(Long subModuleId, String newName) {
        SubModule subModule = subModuleRepository.findById(subModuleId)
                .orElseThrow(() -> new RuntimeException("SubModule not found"));

        if (subModuleRepository.existsByNameAndParentModule(newName, subModule.getParentModule())) {
            throw new RuntimeException("SubModule with this name already exists under the same module");
        }

        subModule.setName(newName);
        subModuleRepository.save(subModule);
        return "SubModule updated successfully";
    }

    // ------------------ Delete SubModule ------------------
    @Transactional
    public String deleteSubModule(Long subModuleId) {
        SubModule subModule = subModuleRepository.findById(subModuleId)
                .orElseThrow(() -> new RuntimeException("SubModule not found"));

        // Remove this submodule from all packages to avoid FK constraint issues
        packageRepository.findAll().forEach(pkg -> {
            if (pkg.getAllowedSubModules() != null) {
                pkg.getAllowedSubModules().remove(subModule);
            }
        });

        subModuleRepository.delete(subModule);
        return "SubModule deleted successfully";
    }
}