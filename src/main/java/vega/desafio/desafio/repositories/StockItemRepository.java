package vega.desafio.desafio.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vega.desafio.desafio.entities.Ingredient;
import vega.desafio.desafio.entities.Stock;
import vega.desafio.desafio.entities.StockItem;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {
    Optional<StockItem> findByIngredientAndStock(Ingredient ingredient, Stock stock);

    List<StockItem> findByIngredientId(Long ingredientId);

    List<StockItem> findByStockIdOrderByIdAsc(Long stockId);
}
