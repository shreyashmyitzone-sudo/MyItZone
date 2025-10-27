package com.myitzone.Service;

import com.myitzone.dto.*;
import com.myitzone.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CompanyService {

    // Create a new company
    CompanyCreationResponse createCompany(CompanyRequest req, String createdBy);

    // Get all companies
    Page<CompanyResponse> getAll(Pageable pageable);

    // Get a single company by ID (with latest enquiry)
    CompanyWithEnquiryResponse getCompanyById(Long id);

    // Update company details
    Company updateCompany(Long id, Company updatedCompany);

    // Delete a company
    String deleteCompany(Long id);

    CompanyResponse getCompanyWithDetails(Long companyId);
}