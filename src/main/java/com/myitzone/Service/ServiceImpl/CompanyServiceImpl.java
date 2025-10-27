package com.myitzone.Service.ServiceImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myitzone.Repository.*;
import com.myitzone.Service.CompanyService;
import com.myitzone.Service.EmailService;
import com.myitzone.dto.*;
import com.myitzone.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepo;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PackageRepository packageRepository;
    private final ModuleRepository moduleRepository;
    private final EnquiryRepository enquiryRepository;
    private final CompanyRepresentativeRepository companyRepresentativeRepository;
    private final SubModuleRepository subModuleRepository;


    @Override
    @Transactional
    public CompanyCreationResponse createCompany(CompanyRequest req, String createdBy) {
        log.info("📌 Starting company creation for '{}', requested by '{}'", req.getName(), createdBy);

        // 1️⃣ Generate unique slug
        String companyName = (req.getName() != null && !req.getName().trim().isEmpty())
                ? req.getName().trim()
                : "Company-" + System.currentTimeMillis();

        String baseSlug = companyName.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (baseSlug.isEmpty()) baseSlug = "company-" + System.currentTimeMillis();

        String slug = baseSlug;
        int count = 1;
        while (companyRepo.findByUrlSlug(slug).isPresent()) {
            slug = baseSlug + "-" + count;
            count++;
        }
        log.info("    → Generated unique slug: {}", slug);

        // 2️⃣ Initialize company
        Company company = Company.builder()
                .name(companyName)
                .fromDate(req.getFromDate())
                .toDate(req.getToDate())
                .address(req.getAddress())
                .typeOfBusiness(req.getTypeOfBusiness())
                .contactPerson(req.getContactPerson())
                .mobileNumber(req.getMobileNumber())
                .email(req.getEmail())
                .urlSlug(slug)
                .createdBy(createdBy)
                .active(true)
                .paymentStatus("PENDING")
                .build();

        company = companyRepo.save(company);

        // 3️⃣ Get approved enquiry and link to company
        if (req.getEnquiryId() != null) {
            Enquiry enquiry = enquiryRepository.findById(req.getEnquiryId())
                    .orElseThrow(() -> new RuntimeException("Enquiry not found"));
            enquiry.setCompany(company);
            enquiryRepository.save(enquiry);

            // 4️⃣ Create company admin with full permissions for enquiry submodules
            String adminUsername = req.getUsername() != null ? req.getUsername() : slug.replaceAll("-", "") + "Admin";
            String adminPassword = req.getPassword() != null ? req.getPassword() : "Admin@" + ((int) (1000 + Math.random() * 9000));

            CompanyAdmin admin = CompanyAdmin.builder()
                    .username(adminUsername)
                    .email(req.getEmail())
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.COMPANY_ADMIN)
                    .company(company)
                    .active(true)
                    .canCreateUsers(true)
                    .canUpdateUsers(true)
                    .canDeleteUsers(true)
                    .canViewUsers(true)
                    .build();
            companyAdminRepository.save(admin);
            // 6️⃣ Assign to all SA2 users for later restrictions
            List<SuperAdminTwo> sa2List = superAdminTwoRepository.findAll();
            for (SuperAdminTwo sa2 : sa2List) {
                List<String> assigned = sa2.getAssignedCompanies();
                if (assigned == null) assigned = new ArrayList<>();
                if (!assigned.contains(company.getUrlSlug())) assigned.add(company.getUrlSlug());
                sa2.setAssignedCompanies(assigned);
                superAdminTwoRepository.save(sa2);
            }

            // 7️⃣ Send credentials
            emailService.sendCompanyAdminCredentials(req.getEmail(), adminUsername, adminPassword, company.getName());

            log.info("✅ Company '{}' created successfully with admin '{}'", company.getName(), adminUsername);

            return CompanyCreationResponse.builder()
                    .companyName(company.getName())
                    .urlSlug(company.getUrlSlug())
                    .adminUsername(adminUsername)
                    .adminPassword(adminPassword)
                    .build();
        } else {
            throw new RuntimeException("Enquiry ID is required to create a company.");
        }
    }

    @Override
    public CompanyWithEnquiryResponse getCompanyById(Long id) {
        Company company = companyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + id));

        Enquiry enquiry = enquiryRepository.findFirstByCompany_IdOrderByCreatedAtDesc(id)
                .orElse(null);

        CompanyWithEnquiryResponse.RepresentativeDto repDto = null;
        List<String> packageNames = List.of();
        List<String> subModuleNames = List.of();

        if (enquiry != null && enquiry.getRepresentative() != null) {
            repDto = new CompanyWithEnquiryResponse.RepresentativeDto(
                    enquiry.getRepresentative().getId(),
                    enquiry.getRepresentative().getUsername()
            );

            packageNames = enquiry.getSelectedPackages().stream()
                    .map(AppPackage::getName)
                    .toList();

            subModuleNames = enquiry.getSelectedSubModules().stream()
                    .map(SubModule::getName)
                    .toList();
        }

        return CompanyWithEnquiryResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .address(company.getAddress())
                .urlSlug(company.getUrlSlug())
                .createdBy(company.getCreatedBy())
                .active(company.isActive())
                .contact(company.getContactPerson())
                .representative(repDto)
                .packageNames(packageNames)
                .subModuleNames(subModuleNames)
                .build();
    }

    @Override
    public Page<CompanyResponse> getAll(Pageable pageable) {
        log.info("📌 Fetching companies from database with pagination...");

        Page<Company> companiesPage = companyRepo.findAll(pageable);
        log.info("✅ Total companies fetched in this page: {}", companiesPage.getNumberOfElements());

        return companiesPage.map(company -> {
            log.debug("🔹 Processing company: {} (ID: {})", company.getName(), company.getId());

            Enquiry enquiry = enquiryRepository.findFirstByCompany_IdOrderByCreatedAtDesc(company.getId())
                    .orElse(null);

            if (enquiry == null) {
                log.debug("❗ No enquiry found for company ID: {}", company.getId());
            } else {
                log.debug("📄 Found enquiry with ID: {} for company ID: {}", enquiry.getId(), company.getId());
            }

            RepresentativePurchaseResponse repResponse = null;
            List<String> packageNames = List.of();
            List<String> subModuleNames = List.of();

            if (enquiry != null) {
                // Packages
                if (enquiry.getSelectedPackages() != null && !enquiry.getSelectedPackages().isEmpty()) {
                    packageNames = enquiry.getSelectedPackages().stream()
                            .map(AppPackage::getName)
                            .toList();
                    subModuleNames = enquiry.getSelectedPackages().stream()
                            .flatMap(pkg -> pkg.getModules().stream())
                            .map(AppModule::getName)
                            .toList();

                    log.debug("📦 Packages: {}", packageNames);
                    log.debug("🗂 Submodules: {}", subModuleNames);
                }

                // Representative info
                if (enquiry.getRepresentative() != null) {
                    repResponse = new RepresentativePurchaseResponse(
                            enquiry.getRepresentative().getId(),
                            enquiry.getRepresentative().getUsername(),
                            packageNames,
                            subModuleNames
                    );
                    log.debug("👤 Representative: {} (ID: {})",
                            enquiry.getRepresentative().getUsername(), enquiry.getRepresentative().getId());
                } else {
                    log.debug("❗ Enquiry has no representative");
                }
            }

            return CompanyResponse.builder()
                    .id(company.getId())
                    .name(company.getName())
                    .address(company.getAddress())
                    .urlSlug(company.getUrlSlug())
                    .createdBy(company.getCreatedBy())
                    .active(company.isActive())
                    .contact(company.getContactPerson())
                    .representative(repResponse)
                    .packageNames(packageNames)
                    .subModuleNames(subModuleNames)
                    .build();
        });
    }

    @Override
    public String deleteCompany(Long id) {
        Company company = companyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + id));
        companyRepo.delete(company);
        return "Company with ID " + id + " deleted successfully.";
    }
    @Override
    @Transactional
    public Company updateCompany(Long id, Company updatedCompany) {
        Company existingCompany = companyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + id));

        // Update the fields you want (example)
        existingCompany.setName(updatedCompany.getName());
        existingCompany.setAddress(updatedCompany.getAddress());
        existingCompany.setContactPerson(updatedCompany.getContactPerson());
        existingCompany.setEmail(updatedCompany.getEmail());
        existingCompany.setMobileNumber(updatedCompany.getMobileNumber());
        existingCompany.setTypeOfBusiness(updatedCompany.getTypeOfBusiness());
        existingCompany.setFromDate(updatedCompany.getFromDate());
        existingCompany.setToDate(updatedCompany.getToDate());
        existingCompany.setActive(updatedCompany.isActive());

        // Save and return updated company
        return companyRepo.save(existingCompany);
    }



    @Override
    public CompanyResponse getCompanyWithDetails(Long companyId) {
        Company company = companyRepo.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        // Fetch first admin for this company
        CompanyAdmin admin = companyAdminRepository.findFirstByCompany_Id(companyId).orElse(null);

        RepresentativePurchaseResponse repResponse = null;
        if (admin != null) {
            repResponse = new RepresentativePurchaseResponse(
                    admin.getId(),
                    admin.getUsername(),
                    List.of(),
                    List.of()
            );
        }

        // Fetch all linked enquiries
        List<Enquiry> enquiries = enquiryRepository.findByCompany_Id(companyId);

        List<String> packageNames = enquiries.stream()
                .flatMap(e -> e.getSelectedPackages().stream())
                .map(AppPackage::getName)
                .distinct()
                .toList();

        List<String> subModuleNames = enquiries.stream()
                .flatMap(e -> e.getSelectedSubModules().stream())
                .map(SubModule::getName)
                .distinct()
                .toList();

        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .address(company.getAddress())
                .urlSlug(company.getUrlSlug())
                .createdBy(company.getCreatedBy())
                .active(company.isActive())
                .contact(company.getContactPerson())
                .representative(repResponse)
                .packageNames(packageNames)
                .subModuleNames(subModuleNames)
                .build();
    }

    private EnquiryResponse mapEnquiryToResponse(Enquiry enquiry) {
        List<String> packageNames = enquiry.getSelectedPackages().stream()
                .map(AppPackage::getName)
                .toList();

        List<String> subModuleNames = enquiry.getSelectedSubModules().stream()
                .map(SubModule::getName)
                .toList();

        EnquiryResponse.RepresentativeInfo repInfo = null;
        if (enquiry.getRepresentative() != null) {
            repInfo = new EnquiryResponse.RepresentativeInfo(
                    enquiry.getRepresentative().getId(),
                    enquiry.getRepresentative().getUsername() // or getContactPerson()
            );
        }

        EnquiryResponse response = new EnquiryResponse();
        response.setCompanyName(enquiry.getCompanyName());
        response.setRepresentative(repInfo);
        response.setPackageNames(packageNames);
        response.setSubModuleNames(subModuleNames);

        return response;
    }
}
