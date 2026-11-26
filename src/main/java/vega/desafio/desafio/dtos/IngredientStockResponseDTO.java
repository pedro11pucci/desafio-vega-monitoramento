package vega.desafio.desafio.dtos;

import vega.desafio.desafio.enums.IngredientType;

public record IngredientStockResponseDTO(
        Long id,
        String name,
        IngredientType type,
        Double quantity
) {
}
