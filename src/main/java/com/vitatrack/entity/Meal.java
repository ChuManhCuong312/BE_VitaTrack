package com.vitatrack.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "meals", indexes = {
    @Index(name = "IX_Meals_UserDate", columnList = "user_id, log_date")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Meal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    /** BREAKFAST | LUNCH | DINNER | SNACK */
    @Column(name = "meal_type", nullable = false, length = 20)
    private String mealType;

    @Column(name = "meal_name", length = 200)
    private String mealName;

    /** Tổng calo của bữa ăn */
    @Column(name = "total_calories", precision = 8, scale = 2)
    private BigDecimal totalCalories;

    @Column(length = 1000)
    private String notes;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "meal", cascade = CascadeType.ALL, fetch = FetchType.LAZY,
               orphanRemoval = true)
    private List<MealItem> items;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
