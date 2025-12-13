package ua.edu.viti.military.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.edu.viti.military.entity.SupplyMovement;
import ua.edu.viti.military.service.SupplyMovementService;

import java.util.List;

@RestController
@RequestMapping("/api/movements")
@RequiredArgsConstructor
@Tag(name = "Movement Log", description = "Журнал операцій (видача/повернення)")
public class SupplyMovementController {

    private final SupplyMovementService movementService;

    @PostMapping("/issue/{vehicleId}")
    @Operation(summary = "Видати техніку (Issue)")
    public ResponseEntity<String> issueVehicle(
            @PathVariable Long vehicleId,
            @RequestParam String recipient,
            @RequestParam String unit,
            @RequestParam(required = false) String notes) {

        movementService.issueVehicle(vehicleId, recipient, unit, notes);
        return ResponseEntity.ok("Техніку успішно видано!");
    }

    @PostMapping("/return/{vehicleId}")
    @Operation(summary = "Повернути техніку (Return)")
    public ResponseEntity<String> returnVehicle(
            @PathVariable Long vehicleId,
            @RequestParam(required = false) String notes) {

        movementService.returnVehicle(vehicleId, notes);
        return ResponseEntity.ok("Техніку успішно повернуто на склад!");
    }

    @GetMapping("/history/{vehicleId}")
    @Operation(summary = "Отримати історію конкретної машини")
    public ResponseEntity<List<SupplyMovement>> getHistory(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(movementService.getHistory(vehicleId));
    }
}