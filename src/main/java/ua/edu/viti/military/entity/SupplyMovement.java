package ua.edu.viti.military.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "supply_movements")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplyMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false) // Ми прив'язуємо до машини, а не до "item" як в прикладі, бо у нас транспорт
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MovementType type;

    @Column(nullable = false)
    private Integer quantity; // Наприклад, 1 машина (або літри пального)

    @Column(length = 100)
    private String recipientName; // Кому видано

    @Column(length = 50)
    private String recipientUnit; // Підрозділ

    @Column(length = 500)
    private String notes;

    @Column(length = 100)
    private String performedBy; // Хто оформив

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime performedAt;

    @Version // Оптимістичне блокування (вимога Stage 2)
    private Long version;
}