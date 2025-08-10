package com.digitaltolk.translation.util;

import com.digitaltolk.translation.entity.Translation;
import com.digitaltolk.translation.repository.TranslationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    private final TranslationRepository repo;

    @Override
    public void run(String... args) {
        // Skip Insertion if already seeded
        log.info("Starting data seeder");
        if (repo.count() >= 100000) {
            logger.info("Skipping data seeder Because there are more than 100K translations in the database");
            return;
        }
        long startTime = System.nanoTime();

        final int TARGET = 100000;
        final int BATCH = 5000;
        Random rnd = new Random(42);

        List<Translation> batch = new ArrayList<>(BATCH);
        for (int i = 1; i <= TARGET; i++) {
            Map<String, String> locales = new HashMap<>();
            locales.put("en", "Text " + i);
            locales.put("fr", "Texte " + i);
            locales.put("es", "Texto " + i);

            List<String> tags = switch (i % 5) {
                case 0 -> List.of("mobile", "homepage");
                case 1 -> List.of("desktop");
                case 2 -> List.of("email", "marketing");
                case 3 -> List.of("admin");
                default -> List.of("common");
            };

            batch.add(Translation.builder()
                    .key("key_" + i)
                    .translations(locales)
                    .tags(tags)
                    .build());

            if (batch.size() == BATCH) {
                repo.saveAll(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) repo.saveAll(batch);
        long endTime = System.nanoTime();

        long elapsedTime = endTime - startTime;
        double durationMillis = (double) elapsedTime / 1000000.0;

        logger.info("Data seeder finished in {} milliseconds", durationMillis);
    }
}
