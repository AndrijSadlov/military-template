package ua.edu.viti.military.dto.response;

import lombok.Data;
import ua.edu.viti.military.entity.FuelType;
import ua.edu.viti.military.entity.VehicleStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class VehicleResponseDTO {
    private Long id;
    private String model;
    private String registrationNumber;
    
    // Вкладений об'єкт категорії
    private VehicleCategoryResponseDTO category;

    private String engineNumber;
    private String chassisNumber;
    private Integer manufactureYear;
    private Integer mileage;
    private FuelType fuelType;
    private Double fuelConsumption;
    
    // Інформація про ТО
    private Integer maintenanceIntervalKm;
    private LocalDate lastMaintenanceDate;
    private Integer lastMaintenanceMileage;

    // Спрощена інформація про водія
    private Long driverId;
    private String driverName; // Прізвище та ініціали

    private VehicleStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}