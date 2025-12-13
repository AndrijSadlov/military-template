package ua.edu.viti.military.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
// Імпорти згідно з твоїм скріншотом:
import ua.edu.viti.military.dto.request.VehicleCreateDTO;
import ua.edu.viti.military.dto.response.VehicleResponseDTO;
import ua.edu.viti.military.entity.Vehicle;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    // Entity -> DTO (Для відповіді)
    // Зверни увагу: я змінив VehicleDTO на VehicleResponseDTO
    VehicleResponseDTO toDto(Vehicle vehicle);

    List<VehicleResponseDTO> toDtoList(List<Vehicle> vehicles);

    // CreateDTO -> Entity (Для створення)
    // Зверни увагу: я змінив шлях імпорту для VehicleCreateDTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    // Ці поля є в Entity, але їх немає в DTO, тому ігноруємо, щоб не було помилок
    Vehicle toEntity(VehicleCreateDTO dto);
}