package com.vitatrack.repository;
import com.vitatrack.entity.HealthAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface HealthAlertRepository extends JpaRepository<HealthAlert, Long> {
    List<HealthAlert> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<HealthAlert> findByUserIdAndIsReadFalse(Long userId);
    long countByUserIdAndIsReadFalse(Long userId);
}
