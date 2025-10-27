package com.myitzone.Service;
import com.myitzone.dto.CompanyCreationResponse;
import com.myitzone.dto.CompanyPackageRequest;
import com.myitzone.entity.Company;

import java.util.List;

public interface CompanyPackageService {
    Company savePackageSelection(CompanyPackageRequest dto);
    List<Company> listPendingCompanies();
    CompanyCreationResponse approveCompanyCreation(Long companyId);
}
