package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.AppService;
import com.myitzone.config.JwtUtil;
import com.myitzone.dto.*;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AppServiceImpl implements AppService {

    private final UserRepository userRepository;
    private final CompanyRepresentativeRepository repRepository;
    private final ModuleRepository moduleRepository;
    private final SubModuleRepository subModuleRepository;
    private final PackageRepository packageRepository;
    private final EnquiryRepository enquiryRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SuperAdminOneRepository superAdminOneRepository;
    private final CompanyAdminRepository companyAdminRepository;



    public AppServiceImpl(UserRepository userRepository,
                          CompanyRepresentativeRepository repRepository,
                          ModuleRepository moduleRepository,
                          SubModuleRepository subModuleRepository,
                          PackageRepository packageRepository,
                          EnquiryRepository enquiryRepository,
                          CompanyRepository companyRepository,
                          SuperAdminOneRepository superAdminOneRepository,
                          CompanyAdminRepository companyAdminRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.repRepository = repRepository;
        this.moduleRepository = moduleRepository;
        this.subModuleRepository = subModuleRepository;
        this.packageRepository = packageRepository;
        this.enquiryRepository = enquiryRepository;
        this.companyRepository = companyRepository;
        this.superAdminOneRepository = superAdminOneRepository;
        this.companyAdminRepository = companyAdminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }


    @Override
    public RepresentativePurchaseResponse getRepresentativePurchase(Long repId) {
        CompanyRepresentative rep = repRepository.findById(repId)
                .orElseThrow(() -> new RuntimeException("Representative not found"));

        Enquiry lastEnquiry = enquiryRepository.findByRepresentative(rep)
                .stream()
                .reduce((first, second) -> second) // get last enquiry
                .orElse(null);

        List<String> packageNames = lastEnquiry != null
                ? lastEnquiry.getSelectedPackages().stream().map(AppPackage::getName).toList()
                : List.of();

        List<String> subModuleNames = lastEnquiry != null
                ? lastEnquiry.getSelectedSubModules().stream().map(SubModule::getName).toList()
                : List.of();

        return new RepresentativePurchaseResponse(
                rep.getId(),
                rep.getUsername(),
                packageNames,
                subModuleNames
        );
    }

    // ------------------ Company Representative ------------------
    @Override
    public String registerRepresentative(CompanyRepresentativeRegisterRequest req) {
        Company company = companyRepository.findByName(req.getCompanyName())
                .orElse(null);

        CompanyRepresentative rep = CompanyRepresentative.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.COMPANY_REPRESENTATIVE)
                .companyName(req.getCompanyName())
                .company(company)
                .contactPerson(req.getContactPerson())
                .contactNumber(req.getContactNumber())
                .email(req.getEmail())
                .build();

        repRepository.save(rep);

        return "Company Representative registered successfully";
    }

//    @Override
//    public String registerRepresentative(CompanyRepresentativeRegisterRequest req) {
//        Company company = companyRepository.findByName(req.getCompanyName())
//                .orElseThrow(() -> new RuntimeException("Company not found"));
//
//        CompanyRepresentative rep = CompanyRepresentative.builder()
//                .username(req.getUsername())
//                .password(passwordEncoder.encode(req.getPassword()))
//                .role(Role.COMPANY_REPRESENTATIVE)
//                .companyName(req.getCompanyName())
//                .company(company) // ✅ set company
//                .fromDate(req.getFromDate())
//                .toDate(req.getToDate())
//                .address(req.getAddress())
//                .typeOfBusiness(req.getTypeOfBusiness())
//                .contactPerson(req.getContactPerson())
//                .contactNumber(req.getContactNumber())
//                .email(req.getEmail())
//                .build();
//
//        repRepository.save(rep);
//
//        // Assign all packages by default
//        List<AppPackage> defaultPackages = packageRepository.findAll();
//        Enquiry enquiry = new Enquiry();
//        enquiry.setRepresentative(rep);
//        enquiry.setCompanyName(req.getCompanyName());
//        enquiry.setSelectedPackages(defaultPackages);
//        enquiryRepository.save(enquiry);
//
//        return "Company Representative registered successfully with default packages";
//    }


    // ------------------ User (Super Admin etc.) ------------------
    @Override
    public AuthResponse loginUser(AuthRequest req) {
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(user);
        return new AuthResponse(token, "User logged in successfully");
    }

    // ------------------ Module Management ------------------
    @Override
    public String createModule(ModuleRequest req) {
        if (req.getParentModuleName() == null || req.getParentModuleName().isEmpty()) {
            if (req.getMainModuleName() == null || req.getMainModuleName().isEmpty()) {
                throw new RuntimeException("Main module name is required");
            }

            if (moduleRepository.existsByName(req.getMainModuleName())) {
                throw new RuntimeException("Module already exists");
            }

            AppModule module = new AppModule();
            module.setName(req.getMainModuleName());
            moduleRepository.save(module);
            return "Main module created successfully";
        }

        AppModule parent = moduleRepository.findFirstByNameIgnoreCase(req.getParentModuleName())
                .orElseThrow(() -> new RuntimeException("Parent module not found"));

        if (req.getSubModuleNames() == null || req.getSubModuleNames().isEmpty()) {
            throw new RuntimeException("At least one submodule name is required");
        }

        int count = 0;
        for (String subName : req.getSubModuleNames()) {
            if (!subModuleRepository.existsByNameAndParentModule(subName, parent)) {
                SubModule subModule = new SubModule();
                subModule.setName(subName);
                subModule.setParentModule(parent);
                subModuleRepository.save(subModule);
                count++;
            }
        }

        return count + " SubModules created successfully under " + parent.getName();
    }

    @Override
    public Page<AppModule> getAllModules(String search, Pageable pageable) {
        if (search == null || search.isEmpty()) {
            return moduleRepository.findAll(pageable);
        } else {
            return moduleRepository.findByNameContainingIgnoreCase(search, pageable);
        }
    }

    // ------------------ Enquiries ------------------
    @Override
    public String selectSubModules(Long repId, List<Long> subModuleIds) {
        CompanyRepresentative rep = repRepository.findById(repId)
                .orElseThrow(() -> new RuntimeException("Representative not found"));

        List<SubModule> selected = subModuleRepository.findAllById(subModuleIds);

        Enquiry enquiry = new Enquiry();
        enquiry.setRepresentative(rep);
        enquiry.setSelectedSubModules(selected);
        enquiryRepository.save(enquiry);

        return "SubModules selected successfully";
    }

    @Override
    @Transactional
    public EnquiryResponse buyPackage(EnquiryRequest req, String token) {

        // 1️⃣ Authenticate representative
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User is not authenticated");
        }

        String email = auth.getName();
        CompanyRepresentative rep = repRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Representative not found"));

        // 2️⃣ Create new enquiry
        Enquiry enquiry = new Enquiry();
        enquiry.setRepresentative(rep);
        enquiry.setPurchase(true);
        enquiry.setCompanyName(rep.getCompany() != null ? rep.getCompany().getName() : rep.getCompanyName());
        enquiry.setCompany(rep.getCompany());

        Set<AppPackage> selectedPackages = new HashSet<>();
        Set<AppModule> selectedModules = new HashSet<>();
        Set<SubModule> selectedSubModules = new HashSet<>();

        // 3️⃣ Process user-selected packages
        if (req.getPurchases() != null && !req.getPurchases().isEmpty()) {
            for (EnquiryRequest.PurchaseItem item : req.getPurchases()) {

                AppPackage pkg = packageRepository.findByName(item.getPackageName())
                        .orElseThrow(() -> new RuntimeException("Package not found: " + item.getPackageName()));
                selectedPackages.add(pkg);

                List<AppModule> packageModules = pkg.getModules();
                if (packageModules == null || packageModules.isEmpty()) {
                    // fallback: get modules from allowed submodules
                    Set<AppModule> moduleSet = pkg.getAllowedSubModules().stream()
                            .map(SubModule::getParentModule)
                            .collect(Collectors.toSet());
                    packageModules = new ArrayList<>(moduleSet);
                }

                if (item.getSubModuleNames() == null || item.getSubModuleNames().isEmpty()) {
                    // Rep selected full modules
                    for (AppModule module : packageModules) {
                        selectedModules.add(module);
                        selectedSubModules.addAll(subModuleRepository.findByParentModule(module));
                    }
                } else {
                    // Rep selected specific submodules only
                    for (String subName : item.getSubModuleNames()) {
                        SubModule sub;
                        if (item.getParentModuleName() != null && !item.getParentModuleName().isEmpty()) {
                            sub = subModuleRepository.findByNameAndParentModule_Name(subName, item.getParentModuleName())
                                    .orElseThrow(() -> new RuntimeException(
                                            "Submodule '" + subName + "' not found under parent '" + item.getParentModuleName() + "'"
                                    ));
                        } else {
                            sub = subModuleRepository.findByName(subName)
                                    .orElseThrow(() -> new RuntimeException("Submodule '" + subName + "' not found"));
                        }
                        selectedSubModules.add(sub);
                        selectedModules.add(sub.getParentModule());
                    }
                }
            }
        }

        // 4️⃣ Always include "Master" module and its submodules
        AppModule masterModule = moduleRepository.findFirstByNameIgnoreCase("Master")
                .orElseThrow(() -> new RuntimeException("Master module not found"));

        selectedModules.add(masterModule);
        selectedSubModules.addAll(subModuleRepository.findByParentModule(masterModule));

        // 5️⃣ Save enquiry
        enquiry.setSelectedPackages(new ArrayList<>(selectedPackages));
        enquiry.setSelectedSubModules(new ArrayList<>(selectedSubModules));
        enquiryRepository.save(enquiry);

        // 6️⃣ Build response
        EnquiryResponse response = new EnquiryResponse();
        response.setRepresentative(new EnquiryResponse.RepresentativeInfo(rep.getId(), rep.getUsername()));
        response.setCompanyName(enquiry.getCompanyName());
        response.setPackageNames(selectedPackages.stream().map(AppPackage::getName).toList());
        response.setModuleNames(selectedModules.stream().map(AppModule::getName).distinct().toList());
        response.setSubModuleNames(selectedSubModules.stream().map(SubModule::getName).distinct().toList());

        return response;
    }

    @Override
    public Page<EnquiryResponse> getAllEnquiries(Pageable pageable) {
        return enquiryRepository.findAll(pageable)
                .map(enquiry -> {
                    EnquiryResponse res = new EnquiryResponse();
                    res.setRepresentative(new EnquiryResponse.RepresentativeInfo(
                            enquiry.getRepresentative().getId(),
                            enquiry.getRepresentative().getUsername()
                    ));
                    res.setCompanyName(enquiry.getCompanyName());
                    res.setPackageNames(enquiry.getSelectedPackages().stream()
                            .map(AppPackage::getName).toList());
                    res.setSubModuleNames(enquiry.getSelectedSubModules().stream()
                            .map(SubModule::getName).toList());
                    res.setModuleNames(enquiry.getSelectedSubModules().stream()
                            .map(sub -> sub.getParentModule().getName())
                            .distinct()
                            .toList());
                    return res;
                });
    }

    @Override
    public EnquiryResponse getRepresentativeEnquiry(Long repId) {
        CompanyRepresentative rep = repRepository.findById(repId)
                .orElseThrow(() -> new RuntimeException("Representative not found"));

        Enquiry enquiry = enquiryRepository.findAll().stream()
                .filter(e -> e.getRepresentative().getId().equals(repId))
                .reduce((first, second) -> second)
                .orElse(null);

        EnquiryResponse response = new EnquiryResponse();
        response.setRepresentative(new EnquiryResponse.RepresentativeInfo(rep.getId(), rep.getUsername()));
        response.setCompanyName(rep.getCompanyName());

        if (enquiry != null) {
            response.setPackageNames(enquiry.getSelectedPackages().stream().map(AppPackage::getName).toList());
            response.setSubModuleNames(enquiry.getSelectedSubModules().stream().map(SubModule::getName).toList());
        }

        return response;
    }

    // ------------------ Company Management ------------------
    @Override
    public Page<Company> getAllCompanies(Pageable pageable) {
        return companyRepository.findAll(pageable);
    }
    @Override
    public Company getCompanyById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + id));
    }

    @Override
    public Company updateCompany(Long id, Company updatedCompany) {
        Company existing = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + id));

        existing.setName(updatedCompany.getName());
        existing.setAddress(updatedCompany.getAddress());
        existing.setTypeOfBusiness(updatedCompany.getTypeOfBusiness());
        existing.setContactPerson(updatedCompany.getContactPerson());
        existing.setMobileNumber(updatedCompany.getMobileNumber());
        existing.setEmail(updatedCompany.getEmail());
        existing.setFromDate(updatedCompany.getFromDate());
        existing.setToDate(updatedCompany.getToDate());

        if (updatedCompany.getPassword() != null && !updatedCompany.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(updatedCompany.getPassword()));
        }

        return companyRepository.save(existing);
    }

    @Override
    public String deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + id));
        companyRepository.delete(company);
        return "Company with ID " + id + " deleted successfully.";
    }

    @Override
    public List<RepresentativePurchaseResponse> getRepresentativePurchases(String adminUsername) {
        CompanyAdmin admin = companyAdminRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        String companyName = admin.getCompany().getName();

        List<CompanyRepresentative> reps = repRepository.findByCompanyName(companyName);
        List<RepresentativePurchaseResponse> responseList = new ArrayList<>();

        for (CompanyRepresentative rep : reps) {
            Enquiry lastEnquiry = enquiryRepository.findByRepresentative(rep)
                    .stream()
                    .reduce((first, second) -> second)
                    .orElse(null);

            if (lastEnquiry == null) continue;

            List<String> packageNames = lastEnquiry.getSelectedPackages().stream()
                    .map(AppPackage::getName).toList();
            List<String> subModuleNames = lastEnquiry.getSelectedSubModules().stream()
                    .map(SubModule::getName).toList();

            responseList.add(new RepresentativePurchaseResponse(
                    rep.getId(),
                    rep.getUsername(),
                    packageNames,
                    subModuleNames
            ));
        }

        return responseList;
    }

    @Override
    public List<PotentialCustomerResponse> getPotentialCustomers() {
        List<CompanyRepresentative> reps = repRepository.findPotentialCustomers();

        return reps.stream()
                .map(rep -> new PotentialCustomerResponse(
                        rep.getId(),
                        rep.getUsername(),
                        rep.getCompanyName(),
                        rep.getSelectedPackages() != null
                                ? rep.getSelectedPackages().stream()
                                .map(AppPackage::getName)
                                .toList()
                                : List.of() // ✅ return empty list instead of null
                ))
                .toList();
    }
    public Page<ManagePackageResponse> getAllPackagesForSelection(Pageable pageable) {
        Page<AppPackage> packages = packageRepository.findAll(pageable);

        return packages.map(pkg -> {
            List<ManagePackageResponse.ModuleInfo> modules = new ArrayList<>();

            // Collect modules from allowed submodules
            Set<AppModule> moduleSet = pkg.getAllowedSubModules().stream()
                    .map(SubModule::getParentModule)
                    .collect(Collectors.toSet());

            for (AppModule module : moduleSet) {
                List<String> subModuleNames = pkg.getAllowedSubModules().stream()
                        .filter(sub -> sub.getParentModule().equals(module))
                        .map(SubModule::getName)
                        .toList();

                modules.add(new ManagePackageResponse.ModuleInfo(module.getName(), subModuleNames));
            }

            // Include fullAccess in constructor
            return new ManagePackageResponse(pkg.getName(), modules);
        });
    }

    @Override
    @Transactional
    public String processEnquiry(EnquiryProcessRequest req) {
        Enquiry enquiry = enquiryRepository.findById(req.getEnquiryId())
                .orElseThrow(() -> new RuntimeException("Enquiry not found"));

        if ("APPROVE".equalsIgnoreCase(req.getAction())) {

            // ✅ Assign representative if provided
            if (req.getRepId() != null) {
                CompanyRepresentative rep = repRepository.findById(req.getRepId())
                        .orElseThrow(() -> new RuntimeException("Representative not found"));
                enquiry.setRepresentative(rep);
            }

            // ✅ Just mark enquiry as approved — do not create company
            enquiry.setStatus(EnquiryStatus.APPROVED);
            enquiry.setPurchase(false);

            enquiryRepository.save(enquiry);
            return "Enquiry approved successfully";

        } else if ("REJECT".equalsIgnoreCase(req.getAction())) {
            enquiry.setStatus(EnquiryStatus.REJECTED);
            enquiryRepository.save(enquiry);
            return "Enquiry rejected successfully";

        } else {
            throw new RuntimeException("Invalid action. Must be APPROVE or REJECT");
        }
    }
}