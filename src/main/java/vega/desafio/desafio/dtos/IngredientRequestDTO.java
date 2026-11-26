package vega.desafio.desafio.dtos;

import vega.desafio.desafio.enums.IngredientType;

public record IngredientRequestDTO(
        String name,
        IngredientType type,
        Double quantity,
        Long stockId,
        String responsible
) {
}
