//package com.myitzone.Service.ServiceImpl;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.myitzone.Repository.*;
//import com.myitzone.Service.CompanyPackageService;
//import com.myitzone.dto.CompanyCreationResponse;
//import com.myitzone.dto.CompanyPackageRequest;
//import com.myitzone.dto.PackageSelection;
//import com.myitzone.entity.*;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class CompanyPackageServiceImpl implements CompanyPackageService {
//
//    private final CompanyRepository companyRepo;
//    private final CompanyAdminRepository companyAdminRepo;
//    private final PasswordEncoder passwordEncoder;
//    private final JavaMailSender mailSender;
//    private final PackageRepository packageRepository;
//    private final CompanyPurchasedPackageRepository companyPurchasedPackageRepository;
//    private final CompanyRepresentativeRepository companyRepresentativeRepository;
//
//
//    @Override
//    public List<Company> listPendingCompanies() {
//        return companyRepo.findAll()
//                .stream()
//                .filter(c -> "PENDING_APPROVAL".equals(c.getStatus()))
//                .collect(Collectors.toList());
//    }