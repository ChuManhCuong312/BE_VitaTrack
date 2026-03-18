package com.vitatrack.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "foods", indexes = {
    @Index(name = "IX_Foods_Name", columnList = "name"),
    @Index(name = "IX_Foods_Category", columnList = "category")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    /** Grain | Protein | Vegetable | Fruit | Dairy | Fat | Beverage */
    @Column(length = 100)
    private String category;

    @Column(name = "calories_per_100g", nullable = false, precision = 8, scale = 2)
    private BigDecimal caloriesPer100g;

    @Column(name = "protein_g", nullable = false, precision = 6, scale = 2)
    private BigDecimal proteinG;

    @Column(name = "fat_g", nullable = false, precision = 6, scale = 2)
    private BigDecimal fatG;

    @Column(name = "carbs_g", nullable = false, precision = 6, scale = 2)
    private BigDecimal carbsG;

    @Column(name = "fiber_g", precision = 6, scale = 2)
    private BigDecimal fiberG;

    @Column(name = "sodium_mg", precision = 8, scale = 2)
    private BigDecimal sodiumMg;

    @Column(name = "sugar_g", precision = 6, scale = 2)
    private BigDecimal sugarG;

    /** JSON array of allergen tags */
    @Column(name = "allergen_tags", length = 500)
    private String allergenTags;

    /** true nếu do người dùng tự thêm */
    @Column(name = "is_custom", nullable = false)
    private boolean isCustom = false;

    /** null nếu là dữ liệu hệ thống */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
