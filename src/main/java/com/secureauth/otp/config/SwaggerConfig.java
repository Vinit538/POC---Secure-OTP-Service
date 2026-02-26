package com.secureauth.otp.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI otpServiceAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:5082");
        localServer.setDescription("Local Development Server");

        Contact contact = new Contact();
        contact.setName("OTP Service Team");
        contact.setEmail("support@example.com");

        License license = new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT");

        Info info = new Info()
                .title("Secure OTP Service API")
                .version("1.0.0")
                .description("Enterprise-grade OTP generation and verification service with email delivery")
                .contact(contact)
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer));
    }
}
