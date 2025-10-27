package com.myitzone.Service;

import com.myitzone.dto.CompanyAdminResponse;
import com.myitzone.dto.UserRequest;
import com.myitzone.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CompanyAdminService {

    UserResponse createUser(String adminUsername, UserRequest request);

    // Existing method (for backward compatibility)
    Page<UserResponse> listUsers(String adminUsername, Pageable pageable);

    // New overloaded method with search
    Page<UserResponse> listUsers(String adminUsername, Pageable pageable, String search);

    UserResponse updateUser(String adminUsername, Long userId, UserRequest request);

    void deleteUser(String adminUsername, Long userId);

    CompanyAdminResponse getCompanyAdminRights(Long adminId);

    List<CompanyAdminResponse> getAllCompanyAdmins();

}