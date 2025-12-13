package ua.edu.viti.military.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import java.time.LocalDateTime;

@Getter
public class VehicleIssuedEvent extends ApplicationEvent {

    private final Long vehicleId;
    private final String registrationNumber;
    private final String recipient;
    private final String performedBy;
    private final LocalDateTime issuedAt; // ✅ Перейменували (було timestamp)

    public VehicleIssuedEvent(Object source, Long vehicleId, String registrationNumber,
                              String recipient, String performedBy) {
        super(source);
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.recipient = recipient;
        this.performedBy = performedBy;
        this.issuedAt = LocalDateTime.now();
    }
}