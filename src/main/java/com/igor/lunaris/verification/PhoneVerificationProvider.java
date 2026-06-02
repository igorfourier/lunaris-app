package com.igor.lunaris.verification;

public interface PhoneVerificationProvider {
    void startVerification(String phoneNumber, VerificationChannel channel);
    boolean checkVerification(String phoneNumber, String code);
}
