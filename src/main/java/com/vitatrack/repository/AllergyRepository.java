package com.vitatrack.repository;
import com.vitatrack.entity.Allergy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AllergyRepository extends JpaRepository<Allergy, Long> {
    List<Allergy> findByUserId(Long userId);
    void deleteByUserIdAndAllergenName(Long userId, String allergenName);
}
