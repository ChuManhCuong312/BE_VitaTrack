package com.vitatrack.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "activity_logs", indexes = {
    @Index(name = "IX_ActivityLogs_UserDate", columnList = "user_id, activity_date")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Nullable – null nếu nhập tay */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private WearableDevice device;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    private Integer steps;

    @Column(name = "calories_burned", precision = 8, scale = 2)
    private BigDecimal caloriesBurned;

    @Column(name = "active_minutes")
    private Integer activeMinutes;

    @Column(name = "heart_rate_avg")
    private Integer heartRateAvg;

    @Column(name = "heart_rate_max")
    private Integer heartRateMax;

    @Column(name = "sleep_hours", precision = 4, scale = 2)
    private BigDecimal sleepHours;

    /** Nguồn đồng bộ */
    @Column(name = "sync_source", length = 50)
    private String syncSource;
}
