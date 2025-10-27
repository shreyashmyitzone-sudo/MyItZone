package com.myitzone.Service.ServiceImpl;

import com.myitzone.Service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    public void sendCompanyAdminCredentials(String toEmail, String username, String password, String companyName) {
        log.info("📧 Preparing to send email to: {}", toEmail);
        log.info("📧 SMTP Config: {}", mailSender.toString());

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

            String subject = "Your Company Admin Credentials";
            String body = "Hello,\n\n" +
                    "Your company \"" + companyName + "\" has been successfully created.\n\n" +
                    "Admin Username: " + username + "\n" +
                    "Admin Password: " + password + "\n\n" +
                    "Please login at: https://your-app-url.com/login\n\n" +
                    "Best Regards,\nMyItZone Team";

            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body, false);

            log.info("📧 Sending email now...");
            mailSender.send(message);
            log.info("✅ Email successfully sent to {}", toEmail);

        } catch (MessagingException me) {
            log.error("❌ MessagingException while sending email to {}: {}", toEmail, me.getMessage(), me);
        } catch (Exception e) {
            log.error("❌ Unexpected error while sending email to {}: {}", toEmail, e.getMessage(), e);
        }
    }
}