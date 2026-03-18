package com.vitatrack.repository;
import com.vitatrack.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface ActivityRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByUserIdAndActivityDate(Long userId, LocalDate date);
    List<ActivityLog> findByUserIdAndActivityDateBetween(Long userId, LocalDate from, LocalDate to);
    List<ActivityLog> findByUserId(Long userId);
}
