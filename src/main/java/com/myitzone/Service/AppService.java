package com.myitzone.Service;

import com.myitzone.dto.*;
import com.myitzone.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AppService {

    // ------------------ Company Representative ------------------
    String registerRepresentative(CompanyRepresentativeRegisterRequest req);

    // ------------------ User (Super Admin etc.) ------------------
    AuthResponse loginUser(AuthRequest req);

    // ------------------ Module Management ------------------
    String createModule(ModuleRequest req);
    Page<AppModule> getAllModules(String search, Pageable pageable);

    // ------------------ Enquiries ------------------
    String selectSubModules(Long repId, List<Long> subModuleIds);
    EnquiryResponse buyPackage(EnquiryRequest req, String token);
    Page<EnquiryResponse> getAllEnquiries(Pageable pageable);
    EnquiryResponse getRepresentativeEnquiry(Long repId);

    // ------------------ Company Management ------------------
    Page<Company> getAllCompanies(Pageable pageable);
    Company getCompanyById(Long id);
    Company updateCompany(Long id, Company updatedCompany);
    String deleteCompany(Long id);

    // ------------------ Representative Purchases ------------------
    List<RepresentativePurchaseResponse> getRepresentativePurchases(String adminUsername);
    RepresentativePurchaseResponse getRepresentativePurchase(Long repId);

    // ------------------ Potential Customers ------------------
    List<PotentialCustomerResponse> getPotentialCustomers();

    // ------------------ Manage Packages ------------------
//    Page<ManagePackageResponse> getAllPackagesForSelection(Pageable pageable);

    /**
     * Approve or reject an enquiry
     *
     * @param request JSON request containing enquiryId, optional repId, and action ("APPROVE"/"REJECT")
     * @return success message
     */
    String processEnquiry(EnquiryProcessRequest request);
}
