# Secure OTP Service - Architecture

## Project Overview
An enterprise-grade Spring Boot microservice for generating, sending, and verifying One-Time Passwords (OTP) with email delivery, MySQL persistence, and automated cleanup.

## Technology Stack
- **Framework**: Spring Boot 3.5.10
- **Language**: Java 17
- **Database**: MySQL 8.0+
- **Email**: JavaMailSender (Gmail SMTP)
- **Build Tool**: Maven
- **Libraries**: Lombok, Twilio SDK

## Architecture Layers

### 1. Controller Layer
**Package**: `com.secureauth.otp.controller`

- **OtpVerificationController**: RESTful API endpoints
  - `POST /api/v1/otp/generate?email={email}` - Generate and send OTP
  - `POST /api/v1/otp/verify?email={email}&otp={code}` - Verify OTP

### 2. Service Layer
**Package**: `com.secureauth.otp.service`

- **OtpVerificationService**: Core business logic
  - Generate secure 6-digit OTP
  - Send OTP via email with professional formatting
  - Verify OTP with expiry and attempt validation
  - Automatic cleanup after successful verification
  - Maximum 3 verification attempts

### 3. Repository Layer
**Package**: `com.secureauth.otp.repository`

- **OtpVerificationRepository**: JPA data access
  - `findByEmail(String email)` - Retrieve OTP by email
  - `deleteByEmail(String email)` - Remove OTP by email

### 4. Entity Layer
**Package**: `com.secureauth.otp.entity`

- **OtpVerification**: Database entity
  - `id` - Primary key (auto-generated)
  - `email` - User email (unique)
  - `otpCode` - 6-digit verification code
  - `expiryTime` - Expiration timestamp (10 minutes)
  - `verificationAttempts` - Failed attempt counter
  - `createdAt` - Creation timestamp

### 5. Utility Layer
**Package**: `com.secureauth.otp.util`

- **SecureOtpGenerator**: Cryptographically secure OTP generation
  - Uses `SecureRandom` for randomness
  - Generates 6-digit numeric codes
  - Utility class with private constructor

### 6. Scheduler Layer
**Package**: `com.secureauth.otp.scheduler`

- **ExpiredOtpCleanupScheduler**: Automated maintenance
  - Runs every 2 minutes
  - Deletes expired OTPs from database
  - Logs cleanup statistics

## Data Flow

### Generate OTP Flow
```
Client Request → OtpVerificationController
                        ↓
                OtpVerificationService
                        ↓
                SecureOtpGenerator (generate code)
                        ↓
                OtpVerificationRepository (persist)
                        ↓
                JavaMailSender (email delivery)
                        ↓
                Response: {"status": "success", "message": "OTP sent"}
```

### Verify OTP Flow
```
Client Request → OtpVerificationController
                        ↓
                OtpVerificationService
                        ↓
                OtpVerificationRepository (retrieve)
                        ↓
                Validation Checks:
                - OTP exists?
                - Not expired?
                - Attempts < 3?
                - Code matches?
                        ↓
        Success: Delete OTP → {"status": "success"}
        Failure: Increment attempts → {"status": "error"}
```

## Database Schema

### Table: `otp_verification`
| Column                | Type         | Constraints                    |
|----------------------|--------------|--------------------------------|
| id                   | BIGINT       | PRIMARY KEY, AUTO_INCREMENT    |
| email                | VARCHAR(255) | NOT NULL, UNIQUE               |
| otp_code             | VARCHAR(6)   | NOT NULL                       |
| expiry_time          | TIMESTAMP    | NOT NULL                       |
| verification_attempts| INT          | NOT NULL, DEFAULT 0            |
| created_at           | TIMESTAMP    | NOT NULL, DEFAULT CURRENT_TIME |

## Configuration

### application.yaml
```yaml
spring:
  application:
    name: secure-otp-service
  datasource:
    url: jdbc:mysql://localhost:3306/otp_db
    username: root
    password: root
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  mail:
    host: smtp.gmail.com
    port: 587
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true
server:
  port: 5082
```

## Security Features
1. **Cryptographic Randomness**: SecureRandom for OTP generation
2. **Time-based Expiry**: 10-minute validity window
3. **One-time Use**: OTP deleted after successful verification
4. **Attempt Limiting**: Maximum 3 verification attempts
5. **Auto Cleanup**: Expired OTPs removed every 2 minutes
6. **Email Uniqueness**: One active OTP per email
7. **Logging**: Comprehensive audit trail with SLF4J

## API Endpoints

### 1. Generate OTP
**Endpoint**: `POST /api/v1/otp/generate`

**Request**:
```
POST /api/v1/otp/generate?email=user@example.com
```

**Response**:
```json
{
  "status": "success",
  "message": "OTP sent successfully to user@example.com"
}
```

### 2. Verify OTP
**Endpoint**: `POST /api/v1/otp/verify`

**Request**:
```
POST /api/v1/otp/verify?email=user@example.com&otp=123456
```

**Success Response**:
```json
{
  "status": "success",
  "message": "OTP verified successfully"
}
```

**Error Responses**:
```json
{
  "status": "error",
  "message": "OTP not found for the provided email"
}
```
```json
{
  "status": "error",
  "message": "OTP has expired. Please request a new one"
}
```
```json
{
  "status": "error",
  "message": "Invalid OTP code"
}
```
```json
{
  "status": "error",
  "message": "Maximum verification attempts exceeded. Please request a new OTP"
}
```

## Design Patterns
1. **Layered Architecture**: Separation of concerns (Controller → Service → Repository)
2. **Dependency Injection**: Constructor injection with Lombok @RequiredArgsConstructor
3. **Repository Pattern**: JPA repositories for data abstraction
4. **Scheduled Tasks**: Spring @Scheduled for automated cleanup
5. **Transaction Management**: @Transactional for ACID compliance
6. **Singleton Pattern**: Utility class with private constructor
7. **RESTful Design**: Resource-based API endpoints

## Key Features
✅ Enterprise-grade OTP generation with SecureRandom
✅ Email delivery with professional formatting
✅ 10-minute expiration window
✅ One-time use enforcement
✅ Maximum 3 verification attempts
✅ Automatic cleanup of expired OTPs (every 2 minutes)
✅ MySQL persistence with JPA
✅ Comprehensive logging with SLF4J
✅ RESTful API with JSON responses
✅ Transaction management for data consistency
✅ Unique email constraint
✅ Professional package structure

## Testing

### cURL Examples

**Generate OTP**:
```bash
curl -X POST "http://localhost:5082/api/v1/otp/generate?email=test@example.com"
```

**Verify OTP**:
```bash
curl -X POST "http://localhost:5082/api/v1/otp/verify?email=test@example.com&otp=123456"
```

## Project Structure
```
com.secureauth.otp/
├── SecureOtpServiceApplication.java
├── controller/
│   └── OtpVerificationController.java
├── service/
│   └── OtpVerificationService.java
├── repository/
│   └── OtpVerificationRepository.java
├── entity/
│   └── OtpVerification.java
├── scheduler/
│   └── ExpiredOtpCleanupScheduler.java
└── util/
    └── SecureOtpGenerator.java
```

## Maven Coordinates
```xml
<groupId>com.secureauth</groupId>
<artifactId>secure-otp-service</artifactId>
<version>1.0.0</version>
```
