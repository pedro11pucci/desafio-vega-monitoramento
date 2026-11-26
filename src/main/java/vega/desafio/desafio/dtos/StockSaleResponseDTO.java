package vega.desafio.desafio.dtos;

import java.time.LocalDateTime;

import vega.desafio.desafio.enums.IngredientType;

public record StockSaleResponseDTO(
        Long id,
        String name,
        IngredientType type,
        LocalDateTime lastTypeChange,
        Double availableQuantity
) {
}
