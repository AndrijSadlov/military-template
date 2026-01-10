package ua.edu.viti.military.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.edu.viti.military.entity.Driver;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    // Знайти водія за номером військового квитка
    Optional<Driver> findByMilitaryId(String militaryId);

    // Знайти за номером прав
    Optional<Driver> findByLicenseNumber(String licenseNumber);

    // Знайти всіх активних/неактивних водіїв
    List<Driver> findByIsActive(Boolean isActive);

    // Знайти водіїв, у яких закінчуються права до певної дати
    List<Driver> findByLicenseExpiryDateBefore(LocalDate date);
}