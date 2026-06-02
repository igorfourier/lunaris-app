package com.igor.lunaris.verification;

import com.igor.lunaris.appointment.Appointment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile({"dev", "test"})
@Slf4j
public class FakeEmailService implements EmailService {

    @Override
    public void sendEmailVerification(String to, String name, String verificationUrl) {
        log.info("========================================");
        log.info("DEV MODE - Email Verification");
        log.info("To: {}", to);
        log.info("Name: {}", name);
        log.info("Verification URL: {}", verificationUrl);
        log.info("========================================");
    }

    @Override
    public void sendAppointmentConfirmed(String to, Appointment appointment) {
        log.info("========================================");
        log.info("DEV MODE - Appointment Confirmed Email");
        log.info("To: {}", to);
        log.info("Appointment: {} on {} at {}", 
                appointment.getService().getName(),
                appointment.getDate(),
                appointment.getStartTime());
        log.info("========================================");
    }
}
