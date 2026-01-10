package ua.edu.viti.military.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VehicleCategoryCreateDTO {

    @NotBlank(message = "Назва категорії обов'язкова")
    @Size(max = 100, message = "Назва занадто довга")
    private String name;

    @NotBlank(message = "Код категорії обов'язковий")
    @Size(max = 20, message = "Код занадто довгий")
    private String code;

    @Size(max = 500)
    private String description;

    @Size(max = 20)
    private String requiredLicense;

    private Integer maxLoadCapacity;
}