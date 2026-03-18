package com.vitatrack.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "expert_consultations")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ExpertConsultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Phải có role = EXPERT */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id", nullable = false)
    private User expert;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** PENDING | ACTIVE | CLOSED */
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    /** Ghi chú tư vấn của chuyên gia */
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String notes;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;
}
