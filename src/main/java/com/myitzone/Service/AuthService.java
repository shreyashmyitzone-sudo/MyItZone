package com.myitzone.Service;

import com.myitzone.dto.*;

public interface AuthService {

    void registerSuperAdminOne(CompanyRepresentativeRegisterRequest req);

    AuthResponse loginSuperAdminOne(AuthRequest req);

    MessageResponse registerSuperAdminTwo(SuperAdminTwoRegisterRequest req, String createdByUsername);

    // ------------------ Super Admin Two ------------------
    AuthResponse loginSuperAdminTwo(AuthRequest req, String companySlug);

    void registerRepresentative(CompanyRepresentativeRegisterRequest req);

    AuthResponse loginRepresentative(AuthRequest req);

    AuthResponse loginCompanyAdmin(CompanyAdminAuthRequest req);

    AuthResponse loginUser(AuthRequest req);
}
