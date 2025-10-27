package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.CompanyAdminRepository;
import com.myitzone.entity.CompanyAdmin;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyAdminDetailsService implements UserDetailsService {

    private final CompanyAdminRepository companyAdminRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        CompanyAdmin admin = companyAdminRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Company Admin not found"));

        return org.springframework.security.core.userdetails.User.builder()
                .username(admin.getUsername())
                .password(admin.getPassword())
                .roles(admin.getRole().name())
                .build();
    }
}
