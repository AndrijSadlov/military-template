package ua.edu.viti.military.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import ua.edu.viti.military.entity.FuelType;
import ua.edu.viti.military.entity.VehicleStatus;
import java.time.LocalDate;

@Data
public class VehicleCreateDTO {

    @NotBlank(message = "Модель обов'язкова")
    private String model;

    @NotBlank(message = "Номерний знак обов'язковий")
    private String registrationNumber;

    @NotNull(message = "ID категорії обов'язковий")
    private Long categoryId;

    private String engineNumber;
    private String chassisNumber;
    private Integer manufactureYear;

    @NotNull(message = "Пробіг обов'язковий")
    @Positive
    private Integer mileage;

    @NotNull(message = "Тип палива обов'язковий")
    private FuelType fuelType;

    private Double fuelConsumption;
    private Integer maintenanceIntervalKm;
    private LocalDate lastMaintenanceDate;
    private Integer lastMaintenanceMileage;

    private Long driverId; // Може бути null (без водія)

    private VehicleStatus status = VehicleStatus.OPERATIONAL;
}