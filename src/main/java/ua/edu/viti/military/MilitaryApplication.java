package ua.edu.viti.military;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing; // <--- Додай цей імпорт

@SpringBootApplication
@EnableJpaAuditing // <--- ДОДАЙ ЦЮ АНОТАЦІЮ! Це "батарейка" для дат.
public class MilitaryApplication {

    public static void main(String[] args) {
        SpringApplication.run(MilitaryApplication.class, args);
    }
}