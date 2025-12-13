package ua.edu.viti.military.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
public class MilitaryEventListener {

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleVehicleIssued(VehicleIssuedEvent event) {
        log.info("📢 [ASYNC EVENT] Початок обробки видачі техніки: {}", event.getRegistrationNumber());
        try {
            Thread.sleep(1000); // Імітація роботи
            log.info("📧 [EMAIL SENT] Повідомлення про видачу {} для {} відправлено.",
                    event.getRegistrationNumber(), event.getRecipient());
        } catch (InterruptedException e) {
            log.error("Помилка", e);
        }
    }
}