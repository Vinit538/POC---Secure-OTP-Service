package com.secureauth.otp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SecureOtpServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecureOtpServiceApplication.class, args);
	}

}
