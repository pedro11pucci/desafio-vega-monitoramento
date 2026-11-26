package vega.desafio.desafio.dtos;

import java.time.LocalDateTime;

import vega.desafio.desafio.enums.IngredientType;
import vega.desafio.desafio.enums.OperationType;

public record MovementResponseDTO(
        Long id,
        Long ingredientId,
        String ingredientName,
        Long stockId,
        String stockName,
        OperationType operationType,
        Double quantity,
        IngredientType ingredientType,
        String responsible,
        LocalDateTime occurredAt
) {
}
