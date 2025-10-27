package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.PackageRepository;
import com.myitzone.Repository.SubModuleRepository;
import com.myitzone.Repository.ModuleRepository;
import com.myitzone.Service.PackageService;
import com.myitzone.dto.PackageRequest;
import com.myitzone.entity.AppModule;
import com.myitzone.entity.AppPackage;
import com.myitzone.entity.SubModule;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Slf4j
@Service
public class PackageServiceImpl implements PackageService {

    private final PackageRepository packageRepository;
    private final ModuleRepository moduleRepository;
    private final SubModuleRepository subModuleRepository;

    public PackageServiceImpl(PackageRepository packageRepository,
                              ModuleRepository moduleRepository,
                              SubModuleRepository subModuleRepository) {
        this.packageRepository = packageRepository;
        this.moduleRepository = moduleRepository;
        this.subModuleRepository = subModuleRepository;
    }

    // ------------------ Create Package ------------------

    @Override
    public String createPackage(PackageRequest req) {
        log.info("📦 Creating package with name '{}'", req.getName());

        // ✅ Check for duplicate package name
        if (packageRepository.existsByName(req.getName())) {
            log.error("❌ Package with name '{}' already exists", req.getName());
            throw new RuntimeException("Package with name '" + req.getName() + "' already exists");
        }

        AppPackage appPackage = new AppPackage();
        appPackage.setName(req.getName());
        appPackage.setPrice(req.getPrice());
        appPackage.setModules(new ArrayList<>());
        appPackage.setAllowedSubModules(new ArrayList<>());

        List<AppModule> finalModules = new ArrayList<>();
        List<SubModule> finalSubModules = new ArrayList<>();

        // ✅ Handle parent module
        if (req.getParentModuleName() != null && !req.getParentModuleName().isEmpty()) {
            log.info("🔍 Looking for parent module '{}'", req.getParentModuleName());
            List<AppModule> parentModules = moduleRepository.findByNameIgnoreCase(req.getParentModuleName());

            if (parentModules.isEmpty()) {
                log.error("❌ Module '{}' not found", req.getParentModuleName());
                throw new RuntimeException("Module '" + req.getParentModuleName() + "' not found");
            }

            if (parentModules.size() > 1) {
                log.warn("⚠️ Multiple modules found with name '{}', using the first one", req.getParentModuleName());
            }

            AppModule parentModule = parentModules.get(0);
            finalModules.add(parentModule);

            // ✅ If subModuleNames is empty, add all submodules under this module
            if (req.getSubModuleNames() == null || req.getSubModuleNames().isEmpty()) {
                List<SubModule> subModules = subModuleRepository.findByParentModule(parentModule);
                finalSubModules.addAll(subModules);
                log.info("🔄 Adding all submodules under module '{}'", parentModule.getName());
            }
        }

        // ✅ Handle specific submodules
        if (req.getSubModuleNames() != null && !req.getSubModuleNames().isEmpty()) {
            for (String subName : req.getSubModuleNames()) {
                log.info("🔍 Looking for submodule '{}' under parent '{}'", subName, req.getParentModuleName());

                SubModule sub;
                if (req.getParentModuleName() != null && !req.getParentModuleName().isEmpty()) {
                    sub = subModuleRepository.findByNameAndParentModule_Name(subName, req.getParentModuleName())
                            .orElseThrow(() -> new RuntimeException(
                                    "Submodule '" + subName + "' not found under parent module '" + req.getParentModuleName() + "'"
                            ));
                } else {
                    sub = subModuleRepository.findByName(subName)
                            .orElseThrow(() -> new RuntimeException("Submodule '" + subName + "' not found"));
                }

                if (!finalSubModules.contains(sub)) {
                    finalSubModules.add(sub);
                    log.info("✅ Submodule '{}' added", subName);
                }

                AppModule parentModule = sub.getParentModule();
                if (!finalModules.contains(parentModule)) {
                    finalModules.add(parentModule);
                    log.info("✅ Parent module '{}' added", parentModule.getName());
                }
            }
        }

        // ✅ Save final package
        appPackage.setModules(finalModules);
        appPackage.setAllowedSubModules(finalSubModules);

        packageRepository.save(appPackage);
        log.info("✅ Package '{}' created successfully with {} modules and {} submodules",
                req.getName(), finalModules.size(), finalSubModules.size());

        return "Package created successfully with " + finalModules.size() +
                " modules and " + finalSubModules.size() + " submodules";
    }

    // ------------------ List All Packages ------------------
    @Override
    public Page<AppPackage> getAllPackages(Pageable pageable) {
        return packageRepository.findAll(pageable);
    }

    public Page<AppPackage> getAllPackages(Pageable pageable, String search) {
        if (search == null || search.isEmpty()) {
            return packageRepository.findAll(pageable);
        } else {
            return packageRepository.searchByName(search, pageable);
        }
    }

    // ------------------ Edit Package ------------------
    @Override
    public String editPackage(Long packageId, PackageRequest req) {
        AppPackage appPackage = packageRepository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Package not found"));

        // Update name and price
        if (req.getName() != null && !req.getName().isEmpty()) {
            appPackage.setName(req.getName());
        }
        appPackage.setPrice(req.getPrice());

        List<AppModule> finalModules = new ArrayList<>();
        List<SubModule> finalSubModules = new ArrayList<>();

        // ------------------ Handle full module update ------------------
        if (req.getParentModuleName() != null && !req.getParentModuleName().isEmpty()) {
            AppModule parentModule = moduleRepository.findFirstByNameIgnoreCase(req.getParentModuleName())
                    .orElseThrow(() -> new RuntimeException("Module '" + req.getParentModuleName() + "' not found"));

            if (!finalModules.contains(parentModule)) {
                finalModules.add(parentModule);
            }

            // If no submodules provided, add all submodules under this module
            if (req.getSubModuleNames() == null || req.getSubModuleNames().isEmpty()) {
                List<SubModule> subModules = subModuleRepository.findByParentModule(parentModule);
                for (SubModule sub : subModules) {
                    if (!finalSubModules.contains(sub)) {
                        finalSubModules.add(sub);
                    }
                }
            }
        }

        // ------------------ Handle specific submodules ------------------
        if (req.getSubModuleNames() != null && !req.getSubModuleNames().isEmpty()) {
            for (String subName : req.getSubModuleNames()) {
                SubModule sub;
                if (req.getParentModuleName() != null && !req.getParentModuleName().isEmpty()) {
                    sub = subModuleRepository.findByNameAndParentModule_Name(subName, req.getParentModuleName())
                            .orElseThrow(() -> new RuntimeException(
                                    "Submodule '" + subName + "' not found under parent module '" + req.getParentModuleName() + "'"
                            ));
                } else {
                    sub = subModuleRepository.findByName(subName)
                            .orElseThrow(() -> new RuntimeException("Submodule '" + subName + "' not found"));
                }

                if (!finalSubModules.contains(sub)) {
                    finalSubModules.add(sub);
                }

                // Ensure parent module is included
                AppModule parent = sub.getParentModule();
                if (!finalModules.contains(parent)) {
                    finalModules.add(parent);
                }
            }
        }

        // Set modules and submodules
        appPackage.setModules(finalModules);
        appPackage.setAllowedSubModules(finalSubModules);

        packageRepository.save(appPackage);

        return "Package updated successfully with " + finalModules.size() +
                " modules and " + finalSubModules.size() + " submodules";
    }
    // ------------------ Delete Package ------------------
    @Transactional
    public String deletePackage(Long packageId) {
        AppPackage appPackage = packageRepository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Package not found"));

        // Remove submodule associations
        if (appPackage.getAllowedSubModules() != null) {
            appPackage.getAllowedSubModules().clear();
        }

        // Remove references in enquiry_selected_packages
        packageRepository.deletePackageReferences(packageId);

        // Delete the package
        packageRepository.delete(appPackage);

        return "Package deleted successfully";
    }
}