package ua.edu.viti.military.dto.response;

import lombok.Data;
import java.time.LocalDate;

@Data
public class DriverResponseDTO {
    private Long id;
    private String militaryId;
    private String firstName;
    private String lastName;
    private String rank;
    private String licenseNumber;
    private String licenseCategories;
    private LocalDate licenseExpiryDate;
    private String phoneNumber;
    private Boolean isActive;
}