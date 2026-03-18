package com.vitatrack.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "health_profiles", indexes = {
    @Index(name = "IX_HealthProfiles_UserId", columnList = "user_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HealthProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** cm */
    @Column(name = "height_cm", precision = 5, scale = 2)
    private BigDecimal heightCm;

    /** kg */
    @Column(name = "weight_kg", precision = 5, scale = 2)
    private BigDecimal weightKg;

    /** MALE | FEMALE | OTHER */
    @Column(length = 10)
    private String gender;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    /** SEDENTARY | LIGHTLY_ACTIVE | MODERATELY_ACTIVE | VERY_ACTIVE | EXTRA_ACTIVE */
    @Column(name = "activity_level", length = 30)
    private String activityLevel;

    /** LOSE_WEIGHT | MAINTAIN | GAIN_MUSCLE */
    @Column(name = "goal_type", length = 30)
    private String goalType;

    @Column(name = "target_weight_kg", precision = 5, scale = 2)
    private BigDecimal targetWeightKg;

    @Column(precision = 4, scale = 2)
    private BigDecimal bmi;

    @Column(precision = 8, scale = 2)
    private BigDecimal bmr;

    @Column(precision = 8, scale = 2)
    private BigDecimal tdee;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
