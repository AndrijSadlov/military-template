package ua.edu.viti.military.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.viti.military.entity.MovementType;
import ua.edu.viti.military.entity.SupplyMovement;
import ua.edu.viti.military.entity.Vehicle;
import ua.edu.viti.military.entity.VehicleStatus;
import ua.edu.viti.military.event.VehicleIssuedEvent;
import ua.edu.viti.military.repository.SupplyMovementRepository;
import ua.edu.viti.military.repository.VehicleRepository;
// ✅ Тепер цей імпорт спрацює, бо ти створив файл MetricsService.java
import ua.edu.viti.military.service.MetricsService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupplyMovementService {

    private final SupplyMovementRepository movementRepository;
    private final VehicleRepository vehicleRepository;

    // ✅ Додаткові сервіси для Етапу 6 та 7
    private final ApplicationEventPublisher eventPublisher;
    private final MetricsService metricsService;

    /**
     * Видати техніку (ISSUE)
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void issueVehicle(Long vehicleId, String recipient, String unit, String notes) {
        log.info("Видача техніки ID: {} отримувачу: {}", vehicleId, recipient);

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Техніку не знайдено"));

        if (vehicle.getStatus() != VehicleStatus.IN_POOL && vehicle.getStatus() != VehicleStatus.OPERATIONAL) {
            throw new RuntimeException("Техніка не доступна для видачі (Статус: " + vehicle.getStatus() + ")");
        }

        vehicle.setStatus(VehicleStatus.ACTIVE);
        vehicleRepository.save(vehicle);

        SupplyMovement movement = new SupplyMovement();
        movement.setVehicle(vehicle);
        movement.setType(MovementType.ISSUE);
        movement.setMovementDate(LocalDateTime.now());
        movement.setRecipient(recipient);
        movement.setUnit(unit);
        movement.setNotes(notes);

        movementRepository.save(movement);

        // ✅ Метрики (тепер не буде червоним)
        metricsService.incrementIssuedCounter();

        // ✅ Події (тепер не буде червоним)
        String currentUser = getCurrentUsername();
        eventPublisher.publishEvent(new VehicleIssuedEvent(
                this,
                vehicle.getId(),
                vehicle.getRegistrationNumber(),
                recipient,
                currentUser
        ));

        log.info("Подію видачі опубліковано для авто {}", vehicle.getRegistrationNumber());
    }

    /**
     * Повернути техніку (RETURN)
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void returnVehicle(Long vehicleId, String notes) {
        log.info("Повернення техніки ID: {}", vehicleId);

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Техніку не знайдено"));

        if (vehicle.getStatus() != VehicleStatus.ACTIVE) {
            throw new RuntimeException("Техніка не була видана або вже повернута");
        }

        vehicle.setStatus(VehicleStatus.IN_POOL);
        vehicleRepository.save(vehicle);

        SupplyMovement movement = new SupplyMovement();
        movement.setVehicle(vehicle);
        movement.setType(MovementType.RETURN);
        movement.setMovementDate(LocalDateTime.now());
        movement.setNotes(notes);

        movementRepository.save(movement);
    }

    /**
     * Отримати історію руху конкретної машини
     */
    public List<SupplyMovement> getHistoryByVehicle(Long vehicleId) {
        return movementRepository.findByVehicleIdOrderByMovementDateDesc(vehicleId);
    }

    // Допоміжний метод для отримання юзера
    private String getCurrentUsername() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "system";
        }
    }
}