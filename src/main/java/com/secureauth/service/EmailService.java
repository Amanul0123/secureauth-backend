package com.secureauth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${app.email.from}")
    private String fromEmail;
    
    @Value("${app.base.url}")
    private String baseUrl;
    
    public void sendEmailConfirmation(String toEmail, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Confirm Your Email Address");
        message.setText("Thank you for registering!\n\n" +
                "Please click the link below to confirm your email address:\n\n" +
                baseUrl + "/confirm-email?token=" + token + "\n\n" +
                "If you didn't create an account, please ignore this email.\n\n" +
                "Best regards,\nSecure Auth Team");
        
        mailSender.send(message);
    }
    
    public void send2FACode(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Your Two-Factor Authentication Code");
        message.setText("Your verification code is: " + code + "\n\n" +
                "This code will expire in 10 minutes.\n\n" +
                "If you didn't request this code, please ignore this email.\n\n" +
                "Best regards,\nSecure Auth Team");
        
        mailSender.send(message);
    }
}
