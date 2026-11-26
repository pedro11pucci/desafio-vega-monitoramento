package vega.desafio.desafio.services;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import vega.desafio.desafio.dtos.MovementResponseDTO;
import vega.desafio.desafio.repositories.MovementRepository;

@Service
public class MovementService {

    private final MovementRepository movementRepository;

    public MovementService(MovementRepository movementRepository) {
        this.movementRepository = movementRepository;
    }

    public List<MovementResponseDTO> getAllMovements(String sortBy, String order) {
        Comparator<MovementResponseDTO> comparator = null;

        if (sortBy != null) {
            String normalizedSortBy = sortBy.toLowerCase(Locale.ROOT);
            comparator = switch (normalizedSortBy) {
                case "date" -> Comparator.comparing(
                        MovementResponseDTO::occurredAt,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                case "stock" -> Comparator.comparing(
                        MovementResponseDTO::stockName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
                default -> throw new IllegalArgumentException("sortBy deve ser 'date' ou 'stock'.");
            };

            String normalizedOrder = order == null ? "asc" : order.toLowerCase(Locale.ROOT);
            if (!normalizedOrder.equals("asc") && !normalizedOrder.equals("desc")) {
                throw new IllegalArgumentException("order deve ser 'asc' ou 'desc'.");
            }
            if (normalizedOrder.equals("desc")) {
                comparator = comparator.reversed();
            }
        }

        List<MovementResponseDTO> movements = movementRepository.findAll().stream()
                .map(movement -> new MovementResponseDTO(
                        movement.getId(),
                        movement.getIngredient().getId(),
                        movement.getIngredient().getName(),
                        movement.getStock().getId(),
                        movement.getStock().getName(),
                        movement.getOperationType(),
                        movement.getQuantity(),
                        movement.getIngredientType(),
                        movement.getResponsible(),
                        movement.getOccurredAt()))
                .toList();

        if (comparator == null) {
            return movements;
        }

        return movements.stream().sorted(comparator).toList();
    }
}
