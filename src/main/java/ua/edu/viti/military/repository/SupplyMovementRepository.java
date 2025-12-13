package ua.edu.viti.military.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ua.edu.viti.military.entity.MovementType;
import ua.edu.viti.military.entity.SupplyMovement;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SupplyMovementRepository extends JpaRepository<SupplyMovement, Long> {

    // Історія операцій для конкретної машини (найновіші зверху)
    List<SupplyMovement> findByVehicleIdOrderByPerformedAtDesc(Long vehicleId);

    // Операції за період
    List<SupplyMovement> findByPerformedAtBetween(LocalDateTime start, LocalDateTime end);

    // Підрахунок кількості операцій певного типу (наприклад, скільки машин видано)
    @Query("SELECT COUNT(m) FROM SupplyMovement m WHERE m.type = :type AND m.performedAt BETWEEN :start AND :end")
    Long countByTypeAndDate(MovementType type, LocalDateTime start, LocalDateTime end);
}