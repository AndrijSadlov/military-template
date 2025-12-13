package ua.edu.viti.military.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

@Service
public class MetricsService {

    private final Counter vehiclesIssuedCounter;

    public MetricsService(MeterRegistry meterRegistry) {
        // Створюємо лічильник для метрик
        this.vehiclesIssuedCounter = Counter.builder("military.vehicles.issued")
                .description("Total number of vehicles issued")
                .tag("type", "combat")
                .register(meterRegistry);
    }

    public void incrementIssuedCounter() {
        vehiclesIssuedCounter.increment();
    }
}