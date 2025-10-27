package com.myitzone.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailConfig {

    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

        // Set Gmail SMTP host and port
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);

        // Gmail credentials
        mailSender.setUsername("shreyashjagtap335@gmail.com");
        mailSender.setPassword("wetvrxmpjnsfrdzc");

        // Additional mail properties
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.debug", "true"); // logs email sending steps

        return mailSender;
    }
}