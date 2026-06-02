package com.igor.lunaris.verification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "email_notification_logs")
@Getter
@Setter
public class EmailNotificationLog extends NotificationLog {

    @Column(name = "subject")
    private String subject;

    @Column(name = "provider_message_id")
    private String providerMessageId;
}
