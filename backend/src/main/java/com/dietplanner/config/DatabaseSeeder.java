package com.dietplanner.config;

import com.dietplanner.model.FoodItem;
import com.dietplanner.repository.FoodItemRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        if (foodItemRepository.count() == 0) {
            log.info("Food collection is empty. Seeding sample food items...");
            try {
                Resource resource = resourceLoader.getResource("classpath:foodItems.json");
                try (InputStream inputStream = resource.getInputStream()) {
                    List<FoodItem> foods = objectMapper.readValue(inputStream, new TypeReference<List<FoodItem>>() {});
                    foodItemRepository.saveAll(foods);
                    log.info("Successfully seeded {} food items.", foods.size());
                }
            } catch (Exception e) {
                log.error("Failed to seed food items: {}", e.getMessage(), e);
            }
        } else {
            log.info("Food database already seeded. Found {} items.", foodItemRepository.count());
        }
    }
}
