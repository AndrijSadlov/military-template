package ua.edu.viti.military.entity;

public enum VehicleStatus {
    OPERATIONAL,        // Справна
    MAINTENANCE_NEEDED, // Потребує ремонту
    IN_USE,             // Використовується (видана)
    IN_STOCK,           // На складі (доступна для видачі)
    WRITTEN_OFF         // Списана
}