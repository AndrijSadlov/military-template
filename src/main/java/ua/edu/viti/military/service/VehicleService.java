package ua.edu.viti.military.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.viti.military.dto.request.VehicleCreateDTO;
import ua.edu.viti.military.dto.response.VehicleCategoryResponseDTO;
import ua.edu.viti.military.dto.response.VehicleResponseDTO;
import ua.edu.viti.military.entity.Driver;
import ua.edu.viti.military.entity.Vehicle;
import ua.edu.viti.military.entity.VehicleCategory;
import ua.edu.viti.military.exception.DuplicateResourceException;
import ua.edu.viti.military.exception.ResourceNotFoundException;
import ua.edu.viti.military.repository.DriverRepository;
import ua.edu.viti.military.repository.VehicleCategoryRepository;
import ua.edu.viti.military.repository.VehicleRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j // Для логування
@Transactional(readOnly = true) // За замовчуванням всі методи тільки читають
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;
    private final DriverRepository driverRepository;

    // --- CREATE ---
    @Transactional // Цей метод змінює дані
    public VehicleResponseDTO create(VehicleCreateDTO dto) {
        log.info("Creating new vehicle with number: {}", dto.getRegistrationNumber());

        // 1. Перевірка унікальності номера
        if (vehicleRepository.existsByRegistrationNumber(dto.getRegistrationNumber())) {
            throw new DuplicateResourceException("Транспорт з номером " + dto.getRegistrationNumber() + " вже існує");
        }

        // 2. Пошук категорії (обов'язково має бути)
        VehicleCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Категорію з ID " + dto.getCategoryId() + " не знайдено"));

        // 3. Пошук водія (опціонально)
        Driver driver = null;
        if (dto.getDriverId() != null) {
            driver = driverRepository.findById(dto.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Водія з ID " + dto.getDriverId() + " не знайдено"));
        }

        // 4. Створення Entity
        Vehicle vehicle = new Vehicle();
        vehicle.setModel(dto.getModel());
        vehicle.setRegistrationNumber(dto.getRegistrationNumber());
        vehicle.setCategory(category);
        vehicle.setEngineNumber(dto.getEngineNumber());
        vehicle.setChassisNumber(dto.getChassisNumber());
        vehicle.setManufactureYear(dto.getManufactureYear());
        vehicle.setMileage(dto.getMileage());
        vehicle.setFuelType(dto.getFuelType());
        vehicle.setFuelConsumption(dto.getFuelConsumption());
        vehicle.setMaintenanceIntervalKm(dto.getMaintenanceIntervalKm());
        vehicle.setLastMaintenanceDate(dto.getLastMaintenanceDate());
        vehicle.setLastMaintenanceMileage(dto.getLastMaintenanceMileage());
        vehicle.setDriver(driver);
        vehicle.setStatus(dto.getStatus());

        // 5. Збереження
        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // 6. Перетворення в DTO для відповіді
        return toResponseDTO(savedVehicle);
    }

    // --- READ ONE ---
    public VehicleResponseDTO getById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Транспорт з ID " + id + " не знайдено"));
        return toResponseDTO(vehicle);
    }

    // --- READ ALL ---
    public List<VehicleResponseDTO> getAll() {
        return vehicleRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // --- SPECIFIC BUSINESS LOGIC ---
    public List<VehicleResponseDTO> getVehiclesRequiringMaintenance() {
        return vehicleRepository.findVehiclesRequiringMaintenance().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    // --- UPDATE (Оновлення) ---
    @Transactional
    public VehicleResponseDTO update(Long id, VehicleCreateDTO dto) {
        // 1. Шукаємо машину
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Транспорт з ID " + id + " не знайдено"));

        // 2. Оновлюємо поля
        vehicle.setModel(dto.getModel());
        vehicle.setRegistrationNumber(dto.getRegistrationNumber());
        vehicle.setMileage(dto.getMileage());
        vehicle.setFuelType(dto.getFuelType());
        vehicle.setStatus(dto.getStatus());
        vehicle.setMaintenanceIntervalKm(dto.getMaintenanceIntervalKm());
        // ... тут можна оновити інші поля (engineNumber, chassisNumber тощо)

        // 3. Оновлюємо категорію, якщо змінилася
        if (!vehicle.getCategory().getId().equals(dto.getCategoryId())) {
            VehicleCategory category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Категорію не знайдено"));
            vehicle.setCategory(category);
        }

        // 4. Оновлюємо водія
        if (dto.getDriverId() != null) {
            Driver driver = driverRepository.findById(dto.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Водія не знайдено"));
            vehicle.setDriver(driver);
        } else {
            vehicle.setDriver(null); // Якщо передали null, відкріплюємо водія
        }

        // 5. Зберігаємо
        Vehicle updated = vehicleRepository.save(vehicle);
        return toResponseDTO(updated);
    }

    // --- DELETE (Видалення) ---
    @Transactional
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Транспорт з ID " + id + " не знайдено");
        }
        vehicleRepository.deleteById(id);
    }
    // --- MAPPING METHOD (Entity -> ResponseDTO) ---
    private VehicleResponseDTO toResponseDTO(Vehicle vehicle) {
        VehicleResponseDTO response = new VehicleResponseDTO();
        response.setId(vehicle.getId());
        response.setModel(vehicle.getModel());
        response.setRegistrationNumber(vehicle.getRegistrationNumber());
        
        // Маппінг категорії
        VehicleCategoryResponseDTO catDTO = new VehicleCategoryResponseDTO();
        catDTO.setId(vehicle.getCategory().getId());
        catDTO.setName(vehicle.getCategory().getName());
        catDTO.setCode(vehicle.getCategory().getCode());
        // ... інші поля категорії за потреби
        response.setCategory(catDTO);

        response.setEngineNumber(vehicle.getEngineNumber());
        response.setChassisNumber(vehicle.getChassisNumber());
        response.setManufactureYear(vehicle.getManufactureYear());
        response.setMileage(vehicle.getMileage());
        response.setFuelType(vehicle.getFuelType());
        response.setFuelConsumption(vehicle.getFuelConsumption());
        response.setMaintenanceIntervalKm(vehicle.getMaintenanceIntervalKm());
        response.setLastMaintenanceDate(vehicle.getLastMaintenanceDate());
        response.setLastMaintenanceMileage(vehicle.getLastMaintenanceMileage());
        response.setStatus(vehicle.getStatus());
        response.setCreatedAt(vehicle.getCreatedAt());
        response.setUpdatedAt(vehicle.getUpdatedAt());

        // Маппінг водія (тільки основні дані)
        if (vehicle.getDriver() != null) {
            response.setDriverId(vehicle.getDriver().getId());
            response.setDriverName(vehicle.getDriver().getLastName() + " " + vehicle.getDriver().getFirstName());
        }

        return response;
    }
}