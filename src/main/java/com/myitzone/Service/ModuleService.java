package com.myitzone.Service;

import com.myitzone.dto.ModuleRequest;
import com.myitzone.entity.AppModule;
import com.myitzone.entity.SubModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ModuleService {

    // ------------------ Create / List ------------------
    String createModule(ModuleRequest req);
    Page<AppModule> getAllModules(String search, Pageable pageable);

    // ------------------ Module Operations ------------------
    String editModule(Long moduleId, String newName);
    String deleteModule(Long moduleId);

    // ------------------ SubModule Operations ------------------
    String editSubModule(Long subModuleId, String newName);
    String deleteSubModule(Long subModuleId);
}