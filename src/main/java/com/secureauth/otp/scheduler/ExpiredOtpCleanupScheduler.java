package com.secureauth.otp.scheduler;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
public class ExpiredOtpCleanupScheduler {

    @PersistenceContext
    private EntityManager entityManager;

    @Scheduled(fixedRate = 120000) // Run every 2 minutes
    @Transactional
    public void cleanupExpiredOtps() {
        log.info("Starting expired OTP cleanup job");
        
        int deletedCount = entityManager
                .createQuery("DELETE FROM OtpVerification o WHERE o.expiryTime < :now")
                .setParameter("now", LocalDateTime.now())
                .executeUpdate();
        
        if (deletedCount > 0) {
            log.info("Deleted {} expired OTP(s)", deletedCount);
        } else {
            log.debug("No expired OTPs found");
        }
    }
}
