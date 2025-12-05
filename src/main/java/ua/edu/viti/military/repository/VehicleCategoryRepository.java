package ua.edu.viti.military.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.edu.viti.military.entity.VehicleCategory;

import java.util.Optional;

@Repository
public interface VehicleCategoryRepository extends JpaRepository<VehicleCategory, Long> {
    
    // Знайти категорію за назвою
    Optional<VehicleCategory> findByName(String name);

    // Знайти за кодом
    Optional<VehicleCategory> findByCode(String code);

    // Перевірити чи існує категорія з таким кодом (для валідації)
    boolean existsByCode(String code);
}