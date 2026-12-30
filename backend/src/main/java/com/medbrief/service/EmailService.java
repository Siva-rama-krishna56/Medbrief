package com.medbrief.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String from;
    private final String frontendUrl;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.from:}") String from,
                        @Value("${medbrief.frontend.url:http://localhost:5173}") String frontendUrl) {
        this.mailSender = mailSender;
        this.from = (from != null && !from.isBlank()) ? from : "noreply@medbrief.local";
        this.frontendUrl = frontendUrl;
    }

    public void sendPasswordResetEmail(String to, String token) {
        String resetUrl = frontendUrl + "/reset-password?token=" + token;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("MedBrief - Reset Your Password");
        message.setText(
            "You requested a password reset for your MedBrief account.\n\n"
            + "Click the link below to reset your password:\n"
            + resetUrl + "\n\n"
            + "This link will expire in 15 minutes.\n\n"
            + "If you did not request this, please ignore this email.\n"
        );
        mailSender.send(message);
    }
}