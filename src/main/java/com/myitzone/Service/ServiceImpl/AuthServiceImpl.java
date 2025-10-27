package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.AuthService;
import com.myitzone.config.JwtUtil;
import com.myitzone.dto.*;
import com.myitzone.entity.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final SuperAdminOneRepository superAdminOneRepository;
    private final CompanyRepresentativeRepository repRepo;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final UserRepository userRepository;

    public AuthServiceImpl(SuperAdminOneRepository superAdminOneRepository,
                           CompanyRepresentativeRepository repRepo,
                           CompanyRepository companyRepository,
                           CompanyAdminRepository companyAdminRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtUtil jwtUtil, UserRepository userRepository,SuperAdminTwoRepository superAdminTwoRepository) {
        this.superAdminOneRepository = superAdminOneRepository;
        this.repRepo = repRepo;
        this.companyRepository = companyRepository;
        this.companyAdminRepository = companyAdminRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.superAdminTwoRepository = superAdminTwoRepository;
    }

    // -------------------- REGISTER SUPER_ADMIN_ONE --------------------
    @Override
    public void registerSuperAdminOne(CompanyRepresentativeRegisterRequest req) {
        SuperAdminOne superAdmin = SuperAdminOne.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.SUPER_ADMIN_ONE)
                .email(req.getEmail())
                .build();
        superAdminOneRepository.save(superAdmin);
        log.info("Registered SuperAdminOne: {}", superAdmin.getUsername());
    }

    @Override
    public AuthResponse loginSuperAdminOne(AuthRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        SuperAdminOne superAdmin = superAdminOneRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("Super Admin not found"));

        String token = jwtUtil.generateToken(superAdmin);
        log.info("Super Admin logged in: {}", superAdmin.getUsername());
        return new AuthResponse(
                "Super Admin logged in successfully!",
                token
        );
    }
    // -------------------- REGISTER SUPER_ADMIN_TWO --------------------
    @Override
    public MessageResponse registerSuperAdminTwo(SuperAdminTwoRegisterRequest req, String createdByUsername) {
        if (superAdminTwoRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new RuntimeException("Super Admin 2 already exists");
        }

        SuperAdminTwo sa2 = new SuperAdminTwo();
        sa2.setUsername(req.getUsername());
        sa2.setPassword(passwordEncoder.encode(req.getPassword()));
        sa2.setEmail(req.getEmail());
        sa2.setRole(Role.SUPER_ADMIN_TWO);
        sa2.setCurrentCompanySlug(null); // optional

        superAdminTwoRepository.save(sa2);

        return new MessageResponse("SUPER_ADMIN_TWO registered successfully!");
    }


    // -------------------- LOGIN SUPER_ADMIN_TWO --------------------
// -------------------- LOGIN SUPER_ADMIN_TWO --------------------
    @Override
    public AuthResponse loginSuperAdminTwo(AuthRequest req, String companySlug) {

        // 1️⃣ Fetch Super Admin 2 by username
        SuperAdminTwo sa2 = superAdminTwoRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("SUPER_ADMIN_2 not found"));

        // 2️⃣ Validate password
        if (!passwordEncoder.matches(req.getPassword(), sa2.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 3️⃣ Verify the company exists
        Company company = companyRepository.findByUrlSlug(companySlug)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        // 4️⃣ Set current company for session
        sa2.setCurrentCompanySlug(companySlug);
        superAdminTwoRepository.save(sa2);

        // 5️⃣ Generate JWT token with companySlug claim
        String token = jwtUtil.generateTokenWithCompany(sa2, companySlug);

        // 6️⃣ Include company info in message
        String message = String.format("SUPER_ADMIN_TWO logged in successfully to company: %s!", company.getName());

        return new AuthResponse(message, token);
    }

    // -------------------- REGISTER REPRESENTATIVE --------------------
    @Override
    public void registerRepresentative(CompanyRepresentativeRegisterRequest req) {
        CompanyRepresentative rep = CompanyRepresentative.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.COMPANY_REPRESENTATIVE)
                .companyName(req.getCompanyName())
                .address(req.getAddress())
                .typeOfBusiness(req.getTypeOfBusiness())
                .contactPerson(req.getContactPerson())
                .contactNumber(req.getContactNumber())
                .email(req.getEmail())
                .fromDate(req.getFromDate())
                .toDate(req.getToDate())
                .build();

        repRepo.save(rep);
        log.info("Registered CompanyRepresentative: {}", rep.getUsername());
    }

    // -------------------- LOGIN REPRESENTATIVE --------------------
    @Override
    public AuthResponse loginRepresentative(AuthRequest req) {
        CompanyRepresentative rep = repRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Representative not found"));

        if (!passwordEncoder.matches(req.getPassword(), rep.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // Generate actual JWT
        String token = jwtUtil.generateToken(rep);
        log.info("Company Representative logged in: {}", rep.getUsername());

        return new AuthResponse(
                "Company Representative logged in successfully!", // fixed message
                token // lowercase 'token'
        );
    }

    // -------------------- LOGIN COMPANY ADMIN --------------------
    @Override
    public AuthResponse loginCompanyAdmin(CompanyAdminAuthRequest req) {
        CompanyAdmin admin = companyAdminRepository.findByUsername(req.getAdminUsername())
                .orElseThrow(() -> new RuntimeException("Company Admin not found"));

        if (!passwordEncoder.matches(req.getAdminPassword(), admin.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        if (admin.getRole() != Role.COMPANY_ADMIN) {
            throw new RuntimeException("User is not a company admin");
        }

        String token = jwtUtil.generateTokenForCompanyAdmin(admin);
        log.info("Company Admin logged in: {}", admin.getUsername());
        return new AuthResponse(
                "Company Admin logged in successfully!",
                token
        );
    }

    @Override
    public AuthResponse loginUser(AuthRequest req) {
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return new AuthResponse("User logged in successfully!", token);
    }
}