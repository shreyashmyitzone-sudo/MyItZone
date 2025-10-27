package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.CompanyAdminRepository;
import com.myitzone.entity.CompanyAdmin;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Map;
@Service
public class RightService {

    private final CompanyAdminRepository companyAdminRepository;

    public RightService(CompanyAdminRepository companyAdminRepository) {
        this.companyAdminRepository = companyAdminRepository;
    }

    @Transactional
    public void restrictCompanyAdminUserRights(Long companyAdminId, Map<String, Boolean> userRights) {
        CompanyAdmin admin = companyAdminRepository.findById(companyAdminId)
                .orElseThrow(() -> new RuntimeException("Company Admin not found"));

        admin.setCanCreateUsers(userRights.getOrDefault("create", false));
        admin.setCanUpdateUsers(userRights.getOrDefault("update", false));
        admin.setCanDeleteUsers(userRights.getOrDefault("delete", false));
        admin.setCanViewUsers(userRights.getOrDefault("view", false));

        companyAdminRepository.save(admin);
    }
}