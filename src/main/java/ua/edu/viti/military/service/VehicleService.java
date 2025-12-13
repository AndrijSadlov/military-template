package ua.edu.viti.military.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.viti.military.dto.request.VehicleCreateDTO;
import ua.edu.viti.military.dto.response.VehicleResponseDTO;
import ua.edu.viti.military.entity.Driver;
import ua.edu.viti.military.entity.Vehicle;
import ua.edu.viti.military.entity.VehicleCategory;
import ua.edu.viti.military.entity.VehicleStatus;
import ua.edu.viti.military.exception.DuplicateResourceException;
import ua.edu.viti.military.exception.ResourceNotFoundException;
import ua.edu.viti.military.mapper.VehicleMapper;
import ua.edu.viti.military.repository.DriverRepository;
import ua.edu.viti.military.repository.VehicleCategoryRepository;
import ua.edu.viti.military.repository.VehicleRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;
    private final DriverRepository driverRepository;
    private final VehicleMapper vehicleMapper;

    // --- CREATE ---
    @Transactional
    // ⚠️ Коли створюємо нову машину, треба очистити список "всі машини", бо він змінився
    @CacheEvict(value = "vehicles", key = "'all'")
    public VehicleResponseDTO create(VehicleCreateDTO dto) {
        log.info("Creating new vehicle with number: {}", dto.getRegistrationNumber());

        if (vehicleRepository.existsByRegistrationNumber(dto.getRegistrationNumber())) {
            throw new DuplicateResourceException("Транспорт з номером " + dto.getRegistrationNumber() + " вже існує");
        }

        Vehicle vehicle = vehicleMapper.toEntity(dto);

        VehicleCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Категорію з ID " + dto.getCategoryId() + " не знайдено"));
        vehicle.setCategory(category);

        if (dto.getDriverId() != null) {
            Driver driver = driverRepository.findById(dto.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Водія з ID " + dto.getDriverId() + " не знайдено"));
            vehicle.setDriver(driver);
        }

        if (vehicle.getStatus() == null) {
            vehicle.setStatus(VehicleStatus.OPERATIONAL);
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toDto(savedVehicle);
    }

    // --- READ ONE ---
    // ✅ Кешуємо конкретну машину по ID
    @Cacheable(value = "vehicles", key = "#id")
    public VehicleResponseDTO getById(Long id) {
        log.info("Fetching vehicle from DB: {}", id); // Цей лог буде тільки 1 раз (коли немає в кеші)
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Транспорт з ID " + id + " не знайдено"));
        return vehicleMapper.toDto(vehicle);
    }

    // --- READ ALL ---
    // ✅ Кешуємо весь список машин
    @Cacheable(value = "vehicles", key = "'all'")
    public List<VehicleResponseDTO> getAll() {
        log.info("Fetching ALL vehicles from DB");
        return vehicleMapper.toDtoList(vehicleRepository.findAll());
    }

    public List<VehicleResponseDTO> getVehiclesRequiringMaintenance() {
        return vehicleMapper.toDtoList(vehicleRepository.findVehiclesRequiringMaintenance());
    }

    // --- UPDATE ---
    @Transactional
    // ⚠️ Очищаємо кеш конкретної машини (бо вона змінилася) і список усіх (бо там теж старі дані)
    @CacheEvict(value = "vehicles", allEntries = true)
    public VehicleResponseDTO update(Long id, VehicleCreateDTO dto) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Транспорт з ID " + id + " не знайдено"));

        vehicle.setModel(dto.getModel());
        vehicle.setRegistrationNumber(dto.getRegistrationNumber());
        vehicle.setMileage(dto.getMileage());
        vehicle.setFuelType(dto.getFuelType());
        vehicle.setStatus(dto.getStatus());
        vehicle.setMaintenanceIntervalKm(dto.getMaintenanceIntervalKm());

        if (!vehicle.getCategory().getId().equals(dto.getCategoryId())) {
            VehicleCategory category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Категорію не знайдено"));
            vehicle.setCategory(category);
        }

        if (dto.getDriverId() != null) {
            Driver driver = driverRepository.findById(dto.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Водія не знайдено"));
            vehicle.setDriver(driver);
        } else {
            vehicle.setDriver(null);
        }

        Vehicle updated = vehicleRepository.save(vehicle);
        return vehicleMapper.toDto(updated);
    }

    // --- DELETE ---
    @Transactional
    // ⚠️ Видаляємо все з кешу машин, щоб не було "мертвих душ"
    @CacheEvict(value = "vehicles", allEntries = true)
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Транспорт з ID " + id + " не знайдено");
        }
        vehicleRepository.deleteById(id);
    }
}