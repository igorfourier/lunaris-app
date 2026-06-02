package com.igor.lunaris.verification;

import com.igor.lunaris.appointment.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Profile("prod")
@RequiredArgsConstructor
@Slf4j
public class MailEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendEmailVerification(String to, String name, String verificationUrl) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Verify your Lunaris account");
            message.setText(String.format(
                    "Hello %s,\n\n" +
                    "Thank you for registering with Lunaris!\n\n" +
                    "Please verify your email address by clicking the link below:\n\n" +
                    "%s\n\n" +
                    "If you didn't create an account, please ignore this email.\n\n" +
                    "Best regards,\n" +
                    "The Lunaris Team",
                    name, verificationUrl
            ));
            mailSender.send(message);
            log.info("Verification email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send verification email to {}", to, e);
            throw new RuntimeException("Failed to send verification email", e);
        }
    }

    @Override
    public void sendAppointmentConfirmed(String to, Appointment appointment) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Appointment Confirmed - " + appointment.getBusiness().getName());
            message.setText(String.format(
                    "Hello %s,\n\n" +
                    "Your appointment has been confirmed!\n\n" +
                    "Business: %s\n" +
                    "Service: %s\n" +
                    "Date: %s\n" +
                    "Time: %s - %s\n\n" +
                    "See you there!\n\n" +
                    "Best regards,\n" +
                    "%s",
                    appointment.getCustomerName(),
                    appointment.getBusiness().getName(),
                    appointment.getService().getName(),
                    appointment.getDate(),
                    appointment.getStartTime(),
                    appointment.getEndTime(),
                    appointment.getBusiness().getName()
            ));
            mailSender.send(message);
            log.info("Appointment confirmation email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send appointment confirmation email to {}", to, e);
        }
    }
}
