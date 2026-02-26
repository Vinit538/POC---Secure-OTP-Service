package com.secureauth.otp.service;

import com.secureauth.otp.entity.OtpVerification;
import com.secureauth.otp.repository.OtpVerificationRepository;
import com.secureauth.otp.util.SecureOtpGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpVerificationService {

    private final OtpVerificationRepository otpRepository;
    private final JavaMailSender mailSender;
    
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MAX_VERIFICATION_ATTEMPTS = 3;

    @Transactional
    public void generateAndSendOtp(String email) {
        log.info("Generating OTP for email: {}", email);
        
        otpRepository.findByEmail(email).ifPresent(existingOtp -> {
            log.info("Deleting existing OTP for email: {}", email);
            otpRepository.delete(existingOtp);
            otpRepository.flush();
        });
        
        String otpCode = SecureOtpGenerator.generateOtp();
        
        OtpVerification otpVerification = new OtpVerification();
        otpVerification.setEmail(email);
        otpVerification.setOtpCode(otpCode);
        otpVerification.setExpiryTime(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        otpVerification.setVerificationAttempts(0);
        
        otpRepository.save(otpVerification);
        sendOtpEmail(email, otpCode);
        
        log.info("OTP generated and sent successfully to: {}", email);
    }

    private void sendOtpEmail(String recipientEmail, String otpCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("Your OTP Verification Code");
        message.setText(String.format(
            "Your OTP verification code is: %s%n%nThis code will expire in %d minutes.%n%nIf you did not request this code, please ignore this email.",
            otpCode, OTP_EXPIRY_MINUTES
        ));
        
        mailSender.send(message);
        log.info("OTP email sent to: {}", recipientEmail);
    }

    @Transactional
    public boolean verifyOtp(String email, String inputOtp) {
        log.info("Verifying OTP for email: {}", email);
        
        OtpVerification otpVerification = otpRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("OTP not found for email: {}", email);
                    return new RuntimeException("OTP not found for the provided email");
                });

        if (otpVerification.getExpiryTime().isBefore(LocalDateTime.now())) {
            log.warn("OTP expired for email: {}", email);
            otpRepository.delete(otpVerification);
            throw new RuntimeException("OTP has expired. Please request a new one");
        }

        if (otpVerification.getVerificationAttempts() >= MAX_VERIFICATION_ATTEMPTS) {
            log.warn("Maximum verification attempts exceeded for email: {}", email);
            otpRepository.delete(otpVerification);
            throw new RuntimeException("Maximum verification attempts exceeded. Please request a new OTP");
        }

        if (!otpVerification.getOtpCode().equals(inputOtp)) {
            otpVerification.setVerificationAttempts(otpVerification.getVerificationAttempts() + 1);
            otpRepository.save(otpVerification);
            log.warn("Invalid OTP provided for email: {}. Attempts: {}", email, otpVerification.getVerificationAttempts());
            throw new RuntimeException("Invalid OTP code");
        }

        otpRepository.delete(otpVerification);
        log.info("OTP verified successfully for email: {}", email);
        return true;
    }
}
