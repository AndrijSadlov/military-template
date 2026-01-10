package ua.edu.viti.military.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.edu.viti.military.dto.request.VehicleCreateDTO;
import ua.edu.viti.military.dto.response.VehicleResponseDTO;
import ua.edu.viti.military.service.VehicleService;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Vehicles", description = "API для управління транспортними засобами")
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    @Operation(summary = "Створити новий транспортний засіб")
    public ResponseEntity<VehicleResponseDTO> create(@Valid @RequestBody VehicleCreateDTO dto) {
        log.info("REST request to create vehicle: {}", dto);
        VehicleResponseDTO created = vehicleService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані про транспорт")
    public ResponseEntity<VehicleResponseDTO> update(@PathVariable Long id, @Valid @RequestBody VehicleCreateDTO dto) {
        log.info("REST request to update vehicle ID: {}", id);
        return ResponseEntity.ok(vehicleService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити транспорт")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("REST request to delete vehicle ID: {}", id);
        vehicleService.delete(id);
        return ResponseEntity.noContent().build(); // Повертає 204 No Content
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати транспорт за ID")
    public ResponseEntity<VehicleResponseDTO> getById(@PathVariable Long id) {
        log.info("REST request to get vehicle ID: {}", id);
        return ResponseEntity.ok(vehicleService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Отримати список всього транспорту")
    public ResponseEntity<List<VehicleResponseDTO>> getAll() {
        log.info("REST request to get all vehicles");
        return ResponseEntity.ok(vehicleService.getAll());
    }

    @GetMapping("/maintenance-needed")
    @Operation(summary = "Отримати список авто, яким потрібне ТО", 
               description = "Повертає машини, у яких (пробіг - останнє ТО) >= інтервал ТО")
    public ResponseEntity<List<VehicleResponseDTO>> getVehiclesRequiringMaintenance() {
        log.info("REST request to get vehicles requiring maintenance");
        return ResponseEntity.ok(vehicleService.getVehiclesRequiringMaintenance());
    }
}