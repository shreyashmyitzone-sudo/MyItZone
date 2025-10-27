package com.myitzone.Service;
public interface EmailService {
    void sendCompanyAdminCredentials(String toEmail, String username, String password, String companyName);
}
