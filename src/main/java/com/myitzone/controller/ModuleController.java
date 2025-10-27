package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.ModuleServiceImpl;
import com.myitzone.dto.ModuleRequest;
import com.myitzone.entity.AppModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin-one/modules")
public class ModuleController {

    private final ModuleServiceImpl moduleServiceImpl;

    public ModuleController(ModuleServiceImpl moduleServiceImpl) {
        this.moduleServiceImpl = moduleServiceImpl;
    }

    // ------------------ Create ------------------
    @PostMapping
    public String createModule(@RequestBody ModuleRequest req) {
        return moduleServiceImpl.createModule(req);
    }

    // ------------------ List All ------------------
    @GetMapping
    public ResponseEntity<Page<AppModule>> getAllModules(
            @RequestParam(required = false) String search,      // optional search
            @RequestParam(defaultValue = "0") int page,         // page number
            @RequestParam(defaultValue = "10") int size,        // page size
            @RequestParam(defaultValue = "id") String sortBy,   // sort field
            @RequestParam(defaultValue = "asc") String sortDir  // sort direction
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending()
        );

        Page<AppModule> modules = moduleServiceImpl.getAllModules(search, pageable);
        return ResponseEntity.ok(modules);
    }

    // ------------------ Edit Module ------------------
    @PutMapping("/module/{moduleId}")
    public String editModule(@PathVariable Long moduleId, @RequestParam String newName) {
        return moduleServiceImpl.editModule(moduleId, newName);
    }

    // ------------------ Delete Module ------------------
    @DeleteMapping("/module/{moduleId}")
    public String deleteModule(@PathVariable Long moduleId) {
        return moduleServiceImpl.deleteModule(moduleId);
    }

    // ------------------ Edit SubModule ------------------
    @PutMapping("/submodule/{subModuleId}")
    public String editSubModule(@PathVariable Long subModuleId, @RequestParam String newName) {
        return moduleServiceImpl.editSubModule(subModuleId, newName);
    }

    // ------------------ Delete SubModule ------------------
    @DeleteMapping("/submodule/{subModuleId}")
    public String deleteSubModule(@PathVariable Long subModuleId) {
        return moduleServiceImpl.deleteSubModule(subModuleId);
    }
}