package com.igor.lunaris.business;

import com.igor.lunaris.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "businesses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Business {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, unique = true, length = 160, name = "public_slug")
    private String publicSlug;

    @Column(length = 180, name = "contact_email")
    private String contactEmail;

    @Column(length = 30, name = "contact_phone")
    private String contactPhone;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, name = "enable_staff_selection")
    private boolean enableStaffSelection;

    @Column(nullable = false, name = "slot_duration_minutes")
    private int slotDurationMinutes;

    @Column(nullable = false, name = "require_service_duration")
    private boolean requireServiceDuration;

    @Column(nullable = false, name = "require_service_price")
    private boolean requireServicePrice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (!active) {
            active = true;
        }
        if (slotDurationMinutes == 0) {
            slotDurationMinutes = 30;
        }
        // Default to true for backward compatibility (appointment-based businesses)
        requireServiceDuration = true;
        requireServicePrice = true;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
