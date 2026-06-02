package com.igor.lunaris.verification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile({"dev", "test"})
@Slf4j
public class FakePhoneVerificationProvider implements PhoneVerificationProvider {

    @Override
    public void startVerification(String phoneNumber, VerificationChannel channel) {
        log.info("========================================");
        log.info("DEV MODE - Phone Verification");
        log.info("Phone: {}", phoneNumber);
        log.info("Channel: {}", channel);
        log.info("PIN CODE: 123456");
        log.info("========================================");
    }

    @Override
    public boolean checkVerification(String phoneNumber, String code) {
        boolean isValid = "123456".equals(code);
        log.info("Checking verification for {}: code={}, valid={}", phoneNumber, code, isValid);
        return isValid;
    }
}
