package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.entity.CompanyAdmin;
import com.myitzone.entity.CompanyRepresentative;
import com.myitzone.entity.SuperAdminTwo;
import com.myitzone.entity.User;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final CompanyRepresentativeRepository repRepo;
    private final SuperAdminOneRepository superAdminOneRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final UserRepository userRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;

    public CustomUserDetailsService(CompanyRepresentativeRepository repRepo,
                                    SuperAdminOneRepository superAdminOneRepository,
                                    CompanyAdminRepository companyAdminRepository,
                                    UserRepository userRepository,
                                    SuperAdminTwoRepository superAdminTwoRepository) {
        this.repRepo = repRepo;
        this.superAdminOneRepository = superAdminOneRepository;
        this.companyAdminRepository = companyAdminRepository;
        this.userRepository = userRepository;
        this.superAdminTwoRepository = superAdminTwoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        return superAdminOneRepository.findByUsername(usernameOrEmail)
                .map(this::buildUserDetails)
                .or(() -> superAdminTwoRepository.findByUsername(usernameOrEmail).map(this::buildUserDetails))
                .or(() -> companyAdminRepository.findByUsername(usernameOrEmail).map(this::buildUserDetails))
                .or(() -> repRepo.findByEmail(usernameOrEmail).map(this::buildUserDetails))
                .or(() -> userRepository.findByUsername(usernameOrEmail).map(this::buildUserDetails))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));
    }

    private UserDetails buildUserDetails(Object entity) {
        String username;
        String password;
        String role;

        if (entity instanceof CompanyRepresentative rep) {
            username = rep.getEmail();
            password = rep.getPassword();
            role = rep.getRole().name();
        } else if (entity instanceof CompanyAdmin admin) {
            username = admin.getUsername();
            password = admin.getPassword();
            role = admin.getRole().name();
        } else if (entity instanceof com.myitzone.entity.SuperAdminOne sa1) {
            username = sa1.getUsername();
            password = sa1.getPassword();
            role = sa1.getRole().name();
        } else if (entity instanceof com.myitzone.entity.SuperAdminTwo sa2) {
            username = sa2.getUsername();
            password = sa2.getPassword();
            role = sa2.getRole().name();
        } else if (entity instanceof User user) {
            username = user.getUsername();
            password = user.getPassword();
            role = user.getRole().name();
        } else {
            throw new IllegalArgumentException("Unknown user entity type");
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(username)
                .password(password)
                .authorities("ROLE_" + role)
                .build();
    }

    // ✅ Add this method to fetch SuperAdminTwo entity
    public SuperAdminTwo getSuperAdminTwoEntity(String username) {
        return superAdminTwoRepository.findByUsernameWithCompanies(username)
                .orElseThrow(() -> new RuntimeException("SA2 not found"));
    }

}
