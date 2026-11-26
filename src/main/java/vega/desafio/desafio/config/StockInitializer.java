package vega.desafio.desafio.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import vega.desafio.desafio.entities.Stock;
import vega.desafio.desafio.repositories.IngredientRepository;
import vega.desafio.desafio.repositories.MovementRepository;
import vega.desafio.desafio.repositories.StockItemRepository;
import vega.desafio.desafio.repositories.StockRepository;

@Configuration
public class StockInitializer {

    @Bean
    CommandLineRunner initializeStocks(
            MovementRepository movementRepository,
            StockItemRepository stockItemRepository,
            IngredientRepository ingredientRepository,
            StockRepository stockRepository,
            JdbcTemplate jdbcTemplate) {
        return args -> {
            movementRepository.deleteAll();
            stockItemRepository.deleteAll();
            ingredientRepository.deleteAll();
            stockRepository.deleteAll();

            jdbcTemplate.execute("ALTER TABLE stock ALTER COLUMN id RESTART WITH 1");

            for (int i = 1; i <= 5; i++) {
                stockRepository.save(new Stock("C" + i, null, null));
            }
        };
    }
}
