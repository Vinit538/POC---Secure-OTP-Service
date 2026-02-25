package com.secureauth.otp.util;

import java.security.SecureRandom;

public class SecureOtpGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int OTP_LENGTH = 6;
    private static final int OTP_MIN = 100000;
    private static final int OTP_MAX = 999999;

    private SecureOtpGenerator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static String generateOtp() {
        int otp = OTP_MIN + SECURE_RANDOM.nextInt(OTP_MAX - OTP_MIN + 1);
        return String.valueOf(otp);
    }
}
