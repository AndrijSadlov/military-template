package ua.edu.viti.military.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "supply_movements")
@Data
public class SupplyMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType type; // ISSUE або RETURN

    @Column(name = "movement_date", nullable = false)
    private LocalDateTime movementDate;

    @Column(name = "recipient")
    private String recipient; // Прізвище отримувача

    @Column(name = "unit")
    private String unit;      // Підрозділ

    @Column(name = "notes")
    private String notes;     // Примітки
}