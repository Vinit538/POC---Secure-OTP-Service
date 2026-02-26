package com.secureauth.otp.controller;

import com.secureauth.otp.service.OtpVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/otp")
@RequiredArgsConstructor
@Tag(name = "OTP Verification", description = "APIs for OTP generation and verification")
public class OtpVerificationController {

    private final OtpVerificationService otpService;

    @PostMapping("/generate")
    @Operation(
        summary = "Generate and send OTP",
        description = "Generates a 6-digit OTP and sends it to the specified email address. OTP expires in 2 minutes."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "OTP sent successfully"),
        @ApiResponse(responseCode = "503", description = "Email service unavailable"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, String>> generateOtp(
            @Parameter(description = "Email address to send OTP", required = true, example = "user@example.com")
            @RequestParam String email) {
        try {
            otpService.generateAndSendOtp(email);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "OTP sent successfully to " + email);
            return ResponseEntity.ok(response);
        } catch (org.springframework.mail.MailException e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Failed to send email. Please check mail server configuration and internet connection.");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/verify")
    @Operation(
        summary = "Verify OTP",
        description = "Verifies the OTP code for the given email address. Maximum 3 attempts allowed."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "OTP verified successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid OTP or verification failed")
    })
    public ResponseEntity<Map<String, String>> verifyOtp(
            @Parameter(description = "Email address", required = true, example = "user@example.com")
            @RequestParam String email,
            @Parameter(description = "6-digit OTP code", required = true, example = "123456")
            @RequestParam String otp) {
        try {
            otpService.verifyOtp(email, otp);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "OTP verified successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}
