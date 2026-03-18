package com.vitatrack.repository;

import com.vitatrack.entity.Food;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {

    @Query("SELECT f FROM Food f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(f.category) LIKE LOWER(CONCAT('%',:q,'%'))")
    Page<Food> searchByNameOrCategory(@Param("q") String query, Pageable pageable);

    Page<Food> findAll(Pageable pageable);

    @Query("SELECT f FROM Food f WHERE " +
           "(:search IS NULL OR LOWER(f.name) LIKE LOWER(CONCAT('%',:search,'%'))) " +
           "AND (:category IS NULL OR f.category = :category)")
    Page<Food> findAllWithFilters(@Param("search") String search,
                                   @Param("category") String category,
                                   Pageable pageable);
}
