package com.igor.lunaris.verification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sms_notification_logs")
@Getter
@Setter
public class SmsNotificationLog extends NotificationLog {

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "provider_verification_sid")
    private String providerVerificationSid;
}
