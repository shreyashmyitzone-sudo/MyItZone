//package com.myitzone.Service.ServiceImpl;
//
//import com.myitzone.Repository.*;
//import com.myitzone.dto.PurchasedPackageResponse;
//import com.myitzone.dto.SubmodulePrintingDTO;
//import com.myitzone.dto.SubmodulePrintingResponseDTO;
//import com.myitzone.entity.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDate;
//import java.time.ZoneId;
//import java.util.*;
//
//@Service
//@RequiredArgsConstructor
//public class BranchServiceImpl {
//
//    private final BranchRepository branchRepository;
//    private final CompanyPurchasedPackageRepository companyPurchasedPackageRepository;
//    private final UserRepository userRepository;
//    private final CompanyAdminRepository companyAdminRepository;
//    private final SuperAdminTwoRepository superAdminTwoRepository;
//    private final BranchSubmodulePrintingRepository branchSubmodulePrintingRepository;
//    private final PackageRepository packageRepository;
//    private final PermissionsService permissionsService;
//
//    @Transactional
//    public Branch createBranch(String username, Branch branch) {
//        Object userOrAdmin = permissionsService.getUserOrAdminFromUsername(username);
//
//        // ---------------- Permission check ----------------
//        if (!permissionsService.hasSubmodulePermission(username, "Master", "Branch", "create")) {
//            throw new RuntimeException("No permission to create Branch for this user");
//        }
//
//        // ---------------- Determine company ----------------
//        Company company = null;
//        if (userOrAdmin instanceof CompanyAdmin admin) {
//            company = admin.getCompany();
//        } else if (userOrAdmin instanceof User user) {
//            company = user.getCompany();
//        }
//
//        if (company == null) {
//            throw new RuntimeException("Cannot determine company for this user");
//        }
//
//        // ---------------- Duplicate check ----------------
//        if (branchRepository.existsByCompanyAndBranchName(company, branch.getBranchName())) {
//            throw new RuntimeException("Branch with this name already exists in your company");
//        }
//
//        branch.setCompany(company);
//
//        // ---------------- GST / PAN / MSME ----------------
//        if ("Yes".equalsIgnoreCase(branch.getMsme()) && (branch.getMsmeSize() == null || branch.getMsmeSize().isEmpty())) {
//            throw new RuntimeException("MSME Size must be provided if MSME is Yes");
//        }
//
//        if (branch.getGstinNo() != null && !branch.getGstinNo().isEmpty()) {
//            branch.setRegUnder("Registered");
//            branch.setPanNumber(extractPan(branch.getGstinNo()));
//            branch.setState(extractState(branch.getGstinNo()));
//        } else {
//            branch.setRegUnder("Unregistered");
//        }
//
//        if (branch.getWef() == null) branch.setWef(LocalDate.now());
//
//        // ---------------- Default Branch ----------------
//        if (Boolean.TRUE.equals(branch.getDefaultBranch())) {
//            branchRepository.findByCompanyAndDefaultBranchTrue(company)
//                    .forEach(b -> {
//                        b.setDefaultBranch(false);
//                        branchRepository.save(b);
//                    });
//        }
//
//        // ---------------- Printing Details ----------------
//        if (branch.getPrintingDetails() != null) {
//            var pd = branch.getPrintingDetails();
//            pd.setBranch(branch);
//
//            if (pd.getAdminEmail() == null) pd.setAdminEmail(company.getEmail());
//            if (pd.getAdminContactNumber() == null) pd.setAdminContactNumber(company.getMobileNumber());
//
//            // Split admin/user contacts
//            String contact = pd.getAdminContactNumber();
//            if (contact != null && contact.contains(",")) {
//                String[] arr = contact.split(",", 2);
//                pd.setAdminContactNumber(arr[0].trim());
//                pd.setUserContactNumber(arr[1].trim());
//            }
//        }
//
//        // ---------------- Eway & Submodule Printing ----------------
//        if (branch.getEwayDetails() != null) branch.getEwayDetails().setBranch(branch);
//        if (branch.getSubmodulePrintings() != null) {
//            branch.getSubmodulePrintings().forEach(sp -> sp.setBranch(branch));
//        }
//
//        return branchRepository.save(branch);
//    }
//
////    public List<PurchasedPackageResponse> getPurchasedPackages(Long branchId) {
////        Branch branch = branchRepository.findById(branchId)
////                .orElseThrow(() -> new RuntimeException("Branch not found"));
////
////        Long companyId = branch.getCompany().getId();
////
////        List<CompanyPurchasedPackage> purchasedPackages = companyPurchasedPackageRepository
////                .findByCompany_IdAndActiveTrue(companyId);
////
////        List<PurchasedPackageResponse> responseList = new ArrayList<>();
////
////        for (CompanyPurchasedPackage cpp : purchasedPackages) {
////            AppPackage appPackage = cpp.getAppPackage();
////
////            if (appPackage.isFullAccess()) continue;
////
////            List<AppModule> paidModules = appPackage.getModules()
////                    .stream()
////                    .filter(m -> !m.isFree())
////                    .toList();
////
////            if (paidModules.isEmpty()) continue;
////
////            PurchasedPackageResponse response = new PurchasedPackageResponse();
////            response.setPackageName(appPackage.getName());
////
////            response.setParentModuleNames(
////                    paidModules.stream()
////                            .map(AppModule::getName)
////                            .toList()
////            );
////
////            response.setSubModuleNames(
////                    paidModules.stream()
////                            .flatMap(m -> m.getSubModules().stream())
////                            .map(SubModule::getName)
////                            .toList()
////            );
////
////            if (!response.getSubModuleNames().isEmpty()) {
////                responseList.add(response);
////            }
////        }
////
////        return responseList;
////    }
//
//    public List<SubmodulePrintingResponseDTO> getSubmodulesForPrinting(Long branchId) {
//        Branch branch = branchRepository.findById(branchId)
//                .orElseThrow(() -> new RuntimeException("Branch not found"));
//
//        Company company = branch.getCompany();
//
//        // Get purchased Sales submodules (ignore Master)
//        List<PurchasedPackageResponse> purchased = getPurchasedPackages(branchId);
//        List<String> salesSubmodules = purchased.stream()
//                .flatMap(p -> p.getSubModuleNames().stream())
//                .toList();
//
//        // Get existing submodule printings for this branch
//        List<BranchSubmodulePrinting> existing = branchSubmodulePrintingRepository.findByBranchId(branchId);
//
//        return salesSubmodules.stream().map(subName -> {
//            Optional<BranchSubmodulePrinting> bspOpt = existing.stream()
//                    .filter(b -> b.getSubmoduleName().equals(subName))
//                    .findFirst();
//
//            return SubmodulePrintingResponseDTO.builder()
//                    .submoduleId(bspOpt.map(BranchSubmodulePrinting::getSubmoduleId).orElse(null))
//                    .submoduleName(subName)
//                    .prefix(bspOpt.map(BranchSubmodulePrinting::getPrefix).orElse(""))
//                    .digits(bspOpt.map(BranchSubmodulePrinting::getDigits).orElse(""))
//                    .suffix(bspOpt.map(BranchSubmodulePrinting::getSuffix).orElse(""))
//                    .companyName(company != null ? company.getName() : "")
//                    .typeOfBusiness(company != null ? company.getTypeOfBusiness() : "")
//                    .address(company != null ? company.getAddress() : "")
//                    .contactPerson(bspOpt.map(BranchSubmodulePrinting::getContactPerson)
//                            .orElse(company != null ? company.getContactPerson() : ""))
//                    .websiteAddress(bspOpt.map(BranchSubmodulePrinting::getWebsiteAddress)
//                            .orElse(company != null ? company.getEmail() : ""))
//                    .adminEmail(bspOpt.map(BranchSubmodulePrinting::getAdminEmail)
//                            .orElse(company != null ? company.getEmail() : ""))
//                    .userEmail(bspOpt.map(BranchSubmodulePrinting::getUserEmail).orElse(""))
//                    .adminContactNumber(bspOpt.map(BranchSubmodulePrinting::getAdminContactNumber)
//                            .orElse(company != null ? company.getMobileNumber() : ""))
//                    .userContactNumber(bspOpt.map(BranchSubmodulePrinting::getUserContactNumber).orElse(""))
//                    .fromDate(bspOpt.map(BranchSubmodulePrinting::getFromDate)
//                            .orElse(company != null && company.getFromDate() != null ?
//                                    company.getFromDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null))
//                    .toDate(bspOpt.map(BranchSubmodulePrinting::getToDate)
//                            .orElse(company != null && company.getToDate() != null ?
//                                    company.getToDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null))
//                    .build();
//        }).toList();
//    }
//
//    @Transactional
//    public Branch saveSubmodulePrintingDetails(Long branchId, List<SubmodulePrintingDTO> printingDTOs) {
//        Branch branch = branchRepository.findById(branchId)
//                .orElseThrow(() -> new RuntimeException("Branch not found"));
//
//        // Get valid purchased submodules for this branch
//        List<String> purchasedSubmodules = getPurchasedPackages(branchId).stream()
//                .flatMap(p -> p.getSubModuleNames().stream())
//                .toList();
//
//        if (branch.getSubmodulePrintings() == null) {
//            branch.setSubmodulePrintings(new ArrayList<>());
//        }
//
//        // Remove old submodules that are being updated
//        List<Long> dtoIds = printingDTOs.stream()
//                .map(SubmodulePrintingDTO::getSubmoduleId)
//                .toList();
//        branch.getSubmodulePrintings().removeIf(bsp -> dtoIds.contains(bsp.getSubmoduleId()));
//
//        // Track used vouchers if uniqueVoucher is true
//        Set<String> usedVouchers = new HashSet<>();
//        if (Boolean.TRUE.equals(branch.getUniqueVoucher())) {
//            branch.getSubmodulePrintings().forEach(bsp ->
//                    usedVouchers.add(bsp.getPrefix() + bsp.getDigits() + bsp.getSuffix())
//            );
//        }
//
//        for (SubmodulePrintingDTO dto : printingDTOs) {
//            if (!purchasedSubmodules.contains(dto.getSubmoduleName())) {
//                continue; // skip submodules not purchased
//            }
//
//            // Unique Voucher check
//            if (Boolean.TRUE.equals(branch.getUniqueVoucher())) {
//                String voucherKey = dto.getPrefix() + dto.getDigits() + dto.getSuffix();
//                if (usedVouchers.contains(voucherKey)) {
//                    throw new RuntimeException("Duplicate voucher found for prefix+digits+suffix: " + voucherKey);
//                }
//                usedVouchers.add(voucherKey);
//            }
//
//            BranchSubmodulePrinting bsp = new BranchSubmodulePrinting();
//            bsp.setBranch(branch);
//            bsp.setSubmoduleId(dto.getSubmoduleId());
//            bsp.setSubmoduleName(dto.getSubmoduleName());
//            bsp.setPrefix(dto.getPrefix());
//            bsp.setDigits(dto.getDigits());
//            bsp.setSuffix(dto.getSuffix());
//
//            // Admin/User email and contact from DTO (request JSON) if present
//            if (dto.getAdminEmail() != null) bsp.setAdminEmail(dto.getAdminEmail());
//            if (dto.getUserEmail() != null) bsp.setUserEmail(dto.getUserEmail());
//            if (dto.getAdminContactNumber() != null) bsp.setAdminContactNumber(dto.getAdminContactNumber());
//            if (dto.getUserContactNumber() != null) bsp.setUserContactNumber(dto.getUserContactNumber());
//
//            // Auto-fill company details if DTO fields are null
//            Company c = branch.getCompany();
//            if (c != null) {
//                bsp.setCompanyName(c.getName());
//                bsp.setTypeOfBusiness(c.getTypeOfBusiness());
//                bsp.setAddress(c.getAddress());
//                bsp.setContactPerson(c.getContactPerson());
//                bsp.setWebsiteAddress(c.getEmail()); // optional
//
//                if (bsp.getAdminEmail() == null || bsp.getUserEmail() == null) {
//                    String email = c.getEmail();
//                    if (email != null && email.contains(",")) {
//                        String[] emails = email.split(",", 2);
//                        if (bsp.getAdminEmail() == null) bsp.setAdminEmail(emails[0].trim());
//                        if (bsp.getUserEmail() == null && emails.length > 1) bsp.setUserEmail(emails[1].trim());
//                    } else {
//                        if (bsp.getAdminEmail() == null) bsp.setAdminEmail(email);
//                    }
//                }
//
//                if (bsp.getAdminContactNumber() == null || bsp.getUserContactNumber() == null) {
//                    String mobile = c.getMobileNumber();
//                    if (mobile != null && mobile.contains(",")) {
//                        String[] numbers = mobile.split(",", 2);
//                        if (bsp.getAdminContactNumber() == null) bsp.setAdminContactNumber(numbers[0].trim());
//                        if (bsp.getUserContactNumber() == null && numbers.length > 1) bsp.setUserContactNumber(numbers[1].trim());
//                    } else {
//                        if (bsp.getAdminContactNumber() == null) bsp.setAdminContactNumber(mobile);
//                    }
//                }
//
//                if (c.getFromDate() != null) {
//                    bsp.setFromDate(c.getFromDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
//                }
//                if (c.getToDate() != null) {
//                    bsp.setToDate(c.getToDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
//                }
//            }
//
//            branch.getSubmodulePrintings().add(bsp);
//        }
//
//        return branchRepository.save(branch);
//    }
//
//
//    public Branch getBranchById(Long branchId) {
//        return branchRepository.findById(branchId)
//                .orElseThrow(() -> new RuntimeException("Branch not found"));
//    }
//
//    @Transactional
//    public Branch updateBranch(Long branchId, Branch updatedBranch) {
//        Branch branch = getBranchById(branchId);
//
//        branch.setBranchName(updatedBranch.getBranchName());
//        branch.setGstinNo(updatedBranch.getGstinNo());
//        branch.setState(updatedBranch.getState());
//        branch.setRegUnder(updatedBranch.getRegUnder());
//        branch.setPanNumber(updatedBranch.getPanNumber());
//        branch.setWef(updatedBranch.getWef());
//        branch.setMsme(updatedBranch.getMsme());
//        branch.setMsmeSize(updatedBranch.getMsmeSize());
//        branch.setBankDetails(updatedBranch.getBankDetails());
//
//        if (updatedBranch.getPrintingDetails() != null) {
//            if (branch.getPrintingDetails() == null) {
//                branch.setPrintingDetails(new BranchPrintingDetails());
//            }
//
//            BranchPrintingDetails pd = branch.getPrintingDetails();
//            BranchPrintingDetails updatedPd = updatedBranch.getPrintingDetails();
//
//            pd.setCompanyName(updatedPd.getCompanyName());
//            pd.setTypeOfBusiness(updatedPd.getTypeOfBusiness());
//            pd.setAddress(updatedPd.getAddress());
//            pd.setAdminEmail(updatedPd.getAdminEmail());
//            pd.setUserEmail(updatedPd.getUserEmail());
//            pd.setContactPerson(updatedPd.getContactPerson());
//            pd.setAdminContactNumber(updatedPd.getAdminContactNumber());
//            pd.setUserContactNumber(updatedPd.getUserContactNumber());
//            pd.setWebsiteAddress(updatedPd.getWebsiteAddress());
//            pd.setFromDate(updatedPd.getFromDate());
//            pd.setToDate(updatedPd.getToDate());
//            pd.setPrefix(updatedPd.getPrefix());
//            pd.setDigits(updatedPd.getDigits());
//            pd.setSuffix(updatedPd.getSuffix());
//        }
//
//        return branchRepository.save(branch);
//    }
//
//    @Transactional
//    public Branch updateBranchWithSubmodules(Long branchId, Map<String, Object> updateRequest) {
//        Branch existingBranch = branchRepository.findById(branchId)
//                .orElseThrow(() -> new RuntimeException("Branch not found"));
//
//        Map<String, Object> branchInfo = (Map<String, Object>) updateRequest.get("branchInfo");
//        if (branchInfo != null) {
//            existingBranch.setBranchName((String) branchInfo.get("branchName"));
//            existingBranch.setGstinNo((String) branchInfo.get("gstinNo"));
//            existingBranch.setRegUnder((String) branchInfo.get("regUnder"));
//            existingBranch.setPanNumber((String) branchInfo.get("panNumber"));
//            existingBranch.setState((String) branchInfo.get("state"));
//            existingBranch.setMsme((String) branchInfo.get("msme"));
//            existingBranch.setMsmeSize((String) branchInfo.get("msmeSize"));
//            existingBranch.setBankDetails((String) branchInfo.get("bankDetails"));
//
//            Object wefObj = branchInfo.get("wef");
//            if (wefObj instanceof String wefStr && !wefStr.isEmpty()) {
//                existingBranch.setWef(LocalDate.parse(wefStr));
//            }
//
//            Map<String, Object> pdMap = (Map<String, Object>) branchInfo.get("printingDetails");
//            if (pdMap != null) {
//                BranchPrintingDetails pd = new BranchPrintingDetails();
//                pd.setCompanyName((String) pdMap.get("companyName"));
//                pd.setTypeOfBusiness((String) pdMap.get("typeOfBusiness"));
//                pd.setAddress((String) pdMap.get("address"));
//                pd.setAdminEmail((String) pdMap.get("adminEmail"));
//                pd.setUserEmail((String) pdMap.get("userEmail"));
//                pd.setContactPerson((String) pdMap.get("contactPerson"));
//                pd.setAdminContactNumber((String) pdMap.get("adminContactNumber"));
//                pd.setUserContactNumber((String) pdMap.get("userContactNumber"));
//                pd.setWebsiteAddress((String) pdMap.get("websiteAddress"));
//                pd.setPrefix((String) pdMap.get("prefix"));
//                pd.setDigits((String) pdMap.get("digits"));
//                pd.setSuffix((String) pdMap.get("suffix"));
//
//                pd.setBranch(existingBranch);
//                existingBranch.setPrintingDetails(pd);
//            }
//        }
//
//        List<Map<String, Object>> submodulesList = (List<Map<String, Object>>) updateRequest.get("submodules");
//        if (submodulesList != null && !submodulesList.isEmpty()) {
//            List<SubmodulePrintingDTO> submoduleDTOs = submodulesList.stream().map(m -> {
//                SubmodulePrintingDTO dto = new SubmodulePrintingDTO();
//                dto.setSubmoduleId(((Number) m.get("submoduleId")).longValue());
//                dto.setSubmoduleName((String) m.get("submoduleName"));
//                dto.setPrefix((String) m.get("prefix"));
//                dto.setDigits((String) m.get("digits"));
//                dto.setSuffix((String) m.get("suffix"));
//                return dto;
//            }).toList();
//
//            saveSubmodulePrintingDetails(existingBranch.getId(), submoduleDTOs);
//        }
//
//        return branchRepository.save(existingBranch);
//    }
//
//    public List<Branch> getAllBranches(String username) {
//        Object userOrAdmin = getUserOrAdminFromUsername(username);
//        Company company = extractCompany(userOrAdmin);
//
//        if (company != null) {
//            return branchRepository.findByCompany(company);
//        } else {
//            return new ArrayList<>();
//        }
//    }
//
//    @Transactional
//    public void deleteBranch(Long branchId) {
//        Branch branch = getBranchById(branchId);
//        branchSubmodulePrintingRepository.deleteByBranchId(branchId);
//        branchRepository.delete(branch);
//    }
//
//    private Object getUserOrAdminFromUsername(String username) {
//        return userRepository.findByUsername(username)
//                .map(u -> (Object) u)
//                .orElseGet(() ->
//                        companyAdminRepository.findByUsername(username)
//                                .map(a -> (Object) a)
//                                .orElseGet(() ->
//                                        superAdminTwoRepository.findByUsername(username)
//                                                .orElseThrow(() -> new RuntimeException("User/Admin not found: " + username))
//                                )
//                );
//    }
//
//    private Company extractCompany(Object userOrAdmin) {
//        if (userOrAdmin instanceof CompanyAdmin admin) {
//            return admin.getCompany();
//        } else if (userOrAdmin instanceof User user) {
//            return user.getCompany();
//        }
//        return null;
//    }
//
//    private String extractPan(String gstin) {
//        if (gstin.length() >= 12) return gstin.substring(2, 12);
//        return "";
//    }
//
//    private String extractState(String gstin) {
//        if (gstin.length() >= 2) return "StateCode-" + gstin.substring(0, 2);
//        return "Unknown";
//    }
//
//    @Transactional
//    public void addPrintingDetails(Long branchId, BranchPrintingDetails printingDetails) {
//        Branch branch = branchRepository.findById(branchId)
//                .orElseThrow(() -> new RuntimeException("Branch not found"));
//
//        printingDetails.setBranch(branch);
//        branch.setPrintingDetails(printingDetails);
//
//        branchRepository.save(branch);
//    }
//
//    @Transactional
//    public Branch updateEwayDetails(Long branchId, EwayDetails ewayDetails) {
//        Branch branch = branchRepository.findById(branchId)
//                .orElseThrow(() -> new RuntimeException("Branch not found"));
//
//        ewayDetails.setBranch(branch); // important
//        branch.setEwayDetails(ewayDetails);
//
//        return branchRepository.save(branch);
//    }
//
//    @Transactional
//    public Branch updateTermsData(Long branchId, String termsData) {
//        Branch branch = branchRepository.findById(branchId)
//                .orElseThrow(() -> new RuntimeException("Branch not found"));
//
//        branch.setTermsData(termsData);
//
//        return branchRepository.save(branch);
//    }
//}
