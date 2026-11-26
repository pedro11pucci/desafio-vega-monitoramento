package vega.desafio.desafio.services;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vega.desafio.desafio.dtos.IngredientRequestDTO;
import vega.desafio.desafio.dtos.IngredientStockResponseDTO;
import vega.desafio.desafio.dtos.IngredientVolumeDTO;
import vega.desafio.desafio.dtos.MovementResponseDTO;
import vega.desafio.desafio.entities.Ingredient;
import vega.desafio.desafio.entities.Movement;
import vega.desafio.desafio.entities.Stock;
import vega.desafio.desafio.entities.StockItem;
import vega.desafio.desafio.enums.IngredientType;
import vega.desafio.desafio.enums.OperationType;
import vega.desafio.desafio.exceptions.InvalidStockType;
import vega.desafio.desafio.exceptions.StockMaximumCapacity;
import vega.desafio.desafio.repositories.IngredientRepository;
import vega.desafio.desafio.repositories.MovementRepository;
import vega.desafio.desafio.repositories.StockItemRepository;
import vega.desafio.desafio.repositories.StockRepository;

@Service
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final StockRepository stockRepository;
    private final MovementRepository movementRepository;
    private final StockItemRepository stockItemRepository;

    public IngredientService(IngredientRepository ingredientRepository,
            StockRepository stockRepository,
            MovementRepository movementRepository,
            StockItemRepository stockItemRepository) {
        this.ingredientRepository = ingredientRepository;
        this.stockRepository = stockRepository;
        this.movementRepository = movementRepository;
        this.stockItemRepository = stockItemRepository;
    }

    @Transactional(noRollbackFor = InvalidStockType.class)
    public MovementResponseDTO storeIngredient(IngredientRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Os dados do ingrediente são obrigatórios.");
        }

        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("O nome do ingrediente é obrigatório.");
        }

        if (request.responsible() == null || request.responsible().isBlank()) {
            throw new IllegalArgumentException("O responsável é obrigatório.");
        }

        if (request.quantity() == null || !Double.isFinite(request.quantity()) || request.quantity() <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        if (request.type() == null) {
            throw new IllegalArgumentException("O tipo do ingrediente é obrigatório.");
        }

        if (request.stockId() == null) {
            throw new IllegalArgumentException("O armazém é obrigatório.");
        }

        Stock stock = stockRepository.findById(request.stockId())
                .orElseThrow(() -> new IllegalArgumentException("Armazém não encontrado: " + request.stockId()));

        IngredientType currentType = stock.getType();

        double stockQuantity = movementRepository.findAll().stream()
                .filter(movement -> movement.getStock().getId().equals(stock.getId()))
                .mapToDouble(movement -> {
                    Double quantity = movement.getQuantity();
                    double value = quantity == null ? 0.0 : quantity;
                    return movement.getOperationType() == OperationType.INPUT
                            ? value
                            : -value;
                })
                .sum();

        if (stockQuantity + request.quantity() > request.type().getCapacity()) {
            throw new StockMaximumCapacity(
                    "A capacidade máxima do armazém " + stock.getName()
                            + " para o tipo " + request.type()
                            + " é " + request.type().getCapacity()
                            + ".");
        }

        if (currentType != null && currentType != request.type()) {
            if (stockQuantity > 0) {
                throw new InvalidStockType(
                        "O armazém " + stock.getName()
                                + " não pode receber o tipo " + request.type()
                                + " enquanto não estiver vazio.");
            }

            if (currentType == IngredientType.DRY) {
                LocalDateTime now = LocalDateTime.now();
                if (stock.getEmptiedAt() == null) {
                    stock.setEmptiedAt(now);
                    stockRepository.save(stock);
                    throw new InvalidStockType(
                            "O armazém " + stock.getName() + " deve aguardar 24 horas após esvaziar antes de receber outro tipo.");
                }

                LocalDateTime availableAt = stock.getEmptiedAt().plus(Duration.ofDays(1));
                if (now.isBefore(availableAt)) {
                    throw new InvalidStockType(
                            "O armazém " + stock.getName() + " só poderá receber outro tipo após " + availableAt + ".");
                }
            }

            stock.setType(request.type());
            stock.setLastTypeChange(LocalDateTime.now());
        } else if (currentType == null) {
            stock.setType(request.type());
            stock.setLastTypeChange(LocalDateTime.now());
        }

        stock.setEmptiedAt(null);

        Ingredient ingredient = ingredientRepository.save(new Ingredient(request.name(), request.type()));
        stockRepository.save(stock);

        Movement movement = movementRepository.save(new Movement(
                ingredient,
                stock,
                OperationType.INPUT,
                request.quantity(),
                request.type(),
                request.responsible(),
                LocalDateTime.now()));

        StockItem stockItem = stockItemRepository
                .findByIngredientAndStock(ingredient, stock)
                .orElse(new StockItem(ingredient, stock, 0.0));
        Double currentStockItemQuantity = stockItem.getQuantity();
        double stockItemQuantity = currentStockItemQuantity == null ? 0.0 : currentStockItemQuantity;
        stockItem.setQuantity(stockItemQuantity + request.quantity());
        stockItemRepository.save(stockItem);

        return new MovementResponseDTO(
                movement.getId(),
                ingredient.getId(),
                ingredient.getName(),
                stock.getId(),
                stock.getName(),
                movement.getOperationType(),
                movement.getQuantity(),
                movement.getIngredientType(),
                movement.getResponsible(),
                movement.getOccurredAt());
    }

    public List<IngredientVolumeDTO> getIngredientVolumes() {
        List<IngredientVolumeDTO> volumes = new ArrayList<>();

        for (IngredientType ingredientType : IngredientType.values()) {
            double total = movementRepository.findAll().stream()
                    .filter(movement -> movement.getIngredientType() == ingredientType)
                    .mapToDouble(movement -> {
                        Double quantity = movement.getQuantity();
                        double value = quantity == null ? 0.0 : quantity;
                        return movement.getOperationType() == OperationType.INPUT
                                ? value
                                : -value;
                    })
                    .sum();

            String typeName = switch (ingredientType) {
                case LIQUID -> "LIQUIDO";
                case REFRIGERATED -> "REFRIGERADO";
                case DRY -> "SECO";
            };

            volumes.add(new IngredientVolumeDTO(typeName, total));
        }

        return volumes;
    }

    public IngredientStockResponseDTO getIngredientById(Long id) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ingrediente não encontrado: " + id));

        double quantity = stockItemRepository.findByIngredientId(id).stream()
                .mapToDouble(item -> {
                    Double itemQuantity = item.getQuantity();
                    return itemQuantity == null ? 0.0 : itemQuantity;
                })
                .sum();

        return new IngredientStockResponseDTO(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getType(),
                quantity);
    }
}
