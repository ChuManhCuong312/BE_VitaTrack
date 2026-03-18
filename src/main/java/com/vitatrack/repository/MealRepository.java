package com.vitatrack.repository;
import com.vitatrack.entity.Meal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findByUserIdAndLogDate(Long userId, LocalDate logDate);
    List<Meal> findByUserIdAndLogDateBetween(Long userId, LocalDate from, LocalDate to);
    List<Meal> findByUserId(Long userId);
}
