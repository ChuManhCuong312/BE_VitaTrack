package com.vitatrack.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "health_alerts")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HealthAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** BMI_OVERWEIGHT | CALORIE_DEFICIT | HIGH_SODIUM | SLEEP_DEFICIT | TACHYCARDIA */
    @Column(name = "alert_type", nullable = false, length = 50)
    private String alertType;

    /** LOW | MEDIUM | HIGH | CRITICAL */
    @Column(nullable = false, length = 10)
    private String severity;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "triggered_value", precision = 10, scale = 2)
    private BigDecimal triggeredValue;

    @Column(name = "threshold_value", precision = 10, scale = 2)
    private BigDecimal thresholdValue;

    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
