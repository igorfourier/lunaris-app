package com.igor.lunaris.verification;

import com.igor.lunaris.appointment.Appointment;

public interface EmailService {
    void sendEmailVerification(String to, String name, String verificationUrl);
    void sendAppointmentConfirmed(String to, Appointment appointment);
}
