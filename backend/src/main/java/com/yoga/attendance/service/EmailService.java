package com.yoga.attendance.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void sendPasswordResetEmail(String to, String token) {
        try {
            String resetLink = "myapp://reset-password?token=" + token;
            System.out.println("\n=== PASSWORD RESET EMAIL ===");
            System.out.println("To: " + to);
            System.out.println("Reset Link: " + resetLink);
            System.out.println("Token: " + token);
            System.out.println("============================\n");
            
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                
                helper.setTo(to);
                helper.setSubject("Reset your Yoga App password");
                helper.setText(getResetEmailTemplate(token), true);
                
                mailSender.send(message);
                System.out.println("Email sent successfully to: " + to);
            } catch (Exception emailError) {
                System.out.println("Email sending failed: " + emailError.getMessage());
                System.out.println("Use the token from console output above");
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to process email", e);
        }
    }
    
    private String getResetEmailTemplate(String token) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><style>" +
                ".btn { background-color: #4CAF50; color: white; padding: 14px 20px; text-decoration: none; border-radius: 4px; display: inline-block; }" +
                "</style></head>" +
                "<body>" +
                "<h2>Reset Your Password</h2>" +
                "<p>Click the button below to reset your password:</p>" +
                "<a href='myapp://reset-password?token=" + token + "' class='btn'>Reset Password</a>" +
                "<p>This link will expire in 15 minutes.</p>" +
                "<p>If you didn't request this, please ignore this email.</p>" +
                "</body>" +
                "</html>";
    }
}
