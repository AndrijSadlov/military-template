package ua.edu.viti.military.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.edu.viti.military.entity.FuelType;
import ua.edu.viti.military.entity.Vehicle;
import ua.edu.viti.military.entity.VehicleStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Пошук за номером
    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);
    boolean existsByRegistrationNumber(String registrationNumber);

    // Простий пошук за статусом
    List<Vehicle> findByStatus(VehicleStatus status);

    // Пошук за категорією
    List<Vehicle> findByCategoryId(Long categoryId);

    // Пошук за типом палива
    List<Vehicle> findByFuelType(FuelType fuelType);

    // === СПЕЦИФІЧНІ ЗАПИТИ ===

    // 1. Запит для визначення машин, яким потрібне ТО
    // Логіка: (Поточний пробіг - Пробіг останнього ТО) >= Інтервал ТО
    @Query("SELECT v FROM Vehicle v WHERE (v.mileage - v.lastMaintenanceMileage) >= v.maintenanceIntervalKm")
    List<Vehicle> findVehiclesRequiringMaintenance();

    // 2. Запит з JOIN FETCH (Вимога викладача!)
    // Завантажує машину одразу разом з категорією одним SQL запитом (вирішує проблему N+1)
    @Query("SELECT v FROM Vehicle v JOIN FETCH v.category WHERE v.status = :status")
    List<Vehicle> findByStatusWithCategory(@Param("status") VehicleStatus status);
}