package ua.edu.viti.military.entity;

public enum VehicleStatus {
    ACTIVE,         // Використовується / На завданні
    IN_POOL,        // В парку (вільна)
    MAINTENANCE,    // На ремонті / ТО
    BROKEN,         // Зламана
    DECOMMISSIONED, // Списана
    OPERATIONAL     // (Можна залишити для сумісності, якщо було)
}