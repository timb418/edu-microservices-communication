package com.example.ecommerce.inventory.config;

import com.example.ecommerce.inventory.entity.InventoryItem;
import com.example.ecommerce.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Seeds 5 products with 100 units each on first startup.
 * Data is persisted in SQLite (./data/inventory.db) so it survives restarts.
 * Re-running will skip products that already exist.
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public ApplicationRunner seedInventory(InventoryRepository repo) {
        return args -> {
            List<InventoryItem> products = List.of(
                new InventoryItem("PROD-001", "Wireless Headphones",  100),
                new InventoryItem("PROD-002", "Mechanical Keyboard",  100),
                new InventoryItem("PROD-003", "USB-C Hub",            100),
                new InventoryItem("PROD-004", "Webcam 4K",            100),
                new InventoryItem("PROD-005", "Desk Lamp LED",        100)
            );

            for (InventoryItem item : products) {
                if (!repo.existsById(item.getProductId())) {
                    repo.save(item);
                    log.info("Seeded product: {} ({})", item.getProductId(), item.getProductName());
                }
            }
            log.info("Inventory initialized. Products available: PROD-001 through PROD-005 (100 units each)");
        };
    }
}
