package ua.edu.viti.military.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class VehicleCategoryResponseDTO {
    private Long id;
    private String name;
    private String code;
    private String description;
    private String requiredLicense;
    private Integer maxLoadCapacity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}