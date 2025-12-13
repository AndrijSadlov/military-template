package ua.edu.viti.military.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.viti.military.entity.MovementType;
import ua.edu.viti.military.entity.SupplyMovement;
import ua.edu.viti.military.entity.Vehicle;
import ua.edu.viti.military.entity.VehicleStatus;
import ua.edu.viti.military.exception.ResourceNotFoundException;
import ua.edu.viti.military.repository.SupplyMovementRepository;
import ua.edu.viti.military.repository.VehicleRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SupplyMovementService {

    private final SupplyMovementRepository movementRepository;
    private final VehicleRepository vehicleRepository;

    /**
     * Видача техніки (ISSUE)
     * Рівень ізоляції REPEATABLE_READ для надійності
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ, rollbackFor = Exception.class)
    public void issueVehicle(Long vehicleId, String recipientName, String unit, String notes) {
        log.info("Видача техніки ID: {} для {}", vehicleId, recipientName);

        // 1. Знайти машину
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Транспорт не знайдено"));

        // 2. Перевірити, чи вона доступна
        if (vehicle.getStatus() != VehicleStatus.OPERATIONAL && vehicle.getStatus() != VehicleStatus.IN_STOCK) {
            throw new IllegalStateException("Ця техніка не готова до видачі (Статус: " + vehicle.getStatus() + ")");
        }

        // 3. Змінити статус машини
        vehicle.setStatus(VehicleStatus.IN_USE);
        vehicleRepository.save(vehicle);

        // 4. Записати в журнал
        createLog(vehicle, MovementType.ISSUE, recipientName, unit, notes);
    }

    /**
     * Повернення техніки (RETURN)
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void returnVehicle(Long vehicleId, String notes) {
        log.info("Повернення техніки ID: {}", vehicleId);

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Транспорт не знайдено"));

        vehicle.setStatus(VehicleStatus.OPERATIONAL);
        vehicleRepository.save(vehicle);

        createLog(vehicle, MovementType.RETURN, null, null, notes);
    }

    /**
     * Отримати історію машини
     */
    public List<SupplyMovement> getHistory(Long vehicleId) {
        return movementRepository.findByVehicleIdOrderByPerformedAtDesc(vehicleId);
    }

    // Допоміжний метод для створення запису
    private void createLog(Vehicle vehicle, MovementType type, String recipient, String unit, String notes) {
        SupplyMovement movement = new SupplyMovement();
        movement.setVehicle(vehicle);
        movement.setType(type);
        movement.setQuantity(1);
        movement.setRecipientName(recipient);
        movement.setRecipientUnit(unit);
        movement.setNotes(notes);
        movement.setPerformedBy("admin"); // Поки що хардкод, пізніше візьмемо з Security
        movement.setPerformedAt(LocalDateTime.now());
        movementRepository.save(movement);
    }
}