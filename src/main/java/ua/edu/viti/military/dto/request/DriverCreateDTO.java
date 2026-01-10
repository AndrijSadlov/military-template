package ua.edu.viti.military.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class DriverCreateDTO {
    @NotBlank(message = "Військовий квиток обов'язковий")
    private String militaryId;

    private String firstName;
    private String lastName;
    private String middleName;
    private String rank;
    private String licenseNumber;
    private String licenseCategories;
    private LocalDate licenseExpiryDate;
    private String phoneNumber;
}