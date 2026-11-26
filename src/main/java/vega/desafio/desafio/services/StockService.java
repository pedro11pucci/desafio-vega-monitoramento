package vega.desafio.desafio.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vega.desafio.desafio.dtos.MovementResponseDTO;
import vega.desafio.desafio.dtos.StockResponseDTO;
import vega.desafio.desafio.dtos.StockSaleResponseDTO;
import vega.desafio.desafio.entities.Movement;
import vega.desafio.desafio.entities.Stock;
import vega.desafio.desafio.entities.StockItem;
import vega.desafio.desafio.enums.IngredientType;
import vega.desafio.desafio.enums.OperationType;
import vega.desafio.desafio.exceptions.NoAvailableWarehouses;
import vega.desafio.desafio.repositories.MovementRepository;
import vega.desafio.desafio.repositories.StockItemRepository;
import vega.desafio.desafio.repositories.StockRepository;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final MovementRepository movementRepository;
    private final StockItemRepository stockItemRepository;

    public StockService(StockRepository stockRepository,
            MovementRepository movementRepository,
            StockItemRepository stockItemRepository) {
        this.stockRepository = stockRepository;
        this.movementRepository = movementRepository;
        this.stockItemRepository = stockItemRepository;
    }

    public List<StockResponseDTO> getAllStocks() {
        return stockRepository.findAll().stream()
                .map(stock -> new StockResponseDTO(
                        stock.getId(),
                        stock.getName(),
                        stock.getType(),
                        stock.getLastTypeChange()))
                .toList();
    }

    public List<StockResponseDTO> getAvailableStocks(Double quantity, IngredientType type) {
        if (quantity == null || !Double.isFinite(quantity) || quantity <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        if (type == null) {
            throw new IllegalArgumentException("O tipo é obrigatório.");
        }

        return stockRepository.findAll().stream()
                .filter(stock -> {
                    double stockQuantity = movementRepository.findAll().stream()
                            .filter(movement -> movement.getStock().getId().equals(stock.getId()))
                            .mapToDouble(movement -> {
                                Double movementQuantity = movement.getQuantity();
                                double value = movementQuantity == null ? 0.0 : movementQuantity;
                                return movement.getOperationType() == OperationType.INPUT
                                        ? value
                                        : -value;
                            })
                            .sum();

                    return stockQuantity >= 0
                            && canAcceptType(stock, type, stockQuantity)
                            && stockQuantity + quantity <= type.getCapacity();
                })
                .map(stock -> new StockResponseDTO(
                        stock.getId(),
                        stock.getName(),
                        stock.getType(),
                        stock.getLastTypeChange()))
                .toList();
    }

        public List<StockSaleResponseDTO> getAvailableStocksForSale(IngredientType type) {
        Map<Long, Double> volumeByStockId = stockItemRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        item -> item.getStock().getId(),
                        Collectors.summingDouble(item -> {
                            Double quantity = item.getQuantity();
                            return quantity == null ? 0.0 : quantity;
                        })));

        List<StockSaleResponseDTO> availableStocks = stockRepository.findAll().stream()
                .filter(stock -> type == null || stock.getType() == type)
                .filter(stock -> volumeByStockId.getOrDefault(stock.getId(), 0.0) > 0.0)
                .map(stock -> new StockSaleResponseDTO(
                        stock.getId(),
                        stock.getName(),
                        stock.getType(),
                        stock.getLastTypeChange(),
                        volumeByStockId.get(stock.getId())))
                .toList();

        if (availableStocks.isEmpty()) {
            throw new NoAvailableWarehouses("Nenhum armazém disponível para venda");
        }

        return availableStocks;
    }

    @Transactional
    public List<MovementResponseDTO> outputStock(Long stockId, Double quantity) {
        if (quantity == null || !Double.isFinite(quantity) || quantity <= 0.0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new IllegalArgumentException("Armazém não encontrado: " + stockId));

        List<StockItem> stockItems = stockItemRepository.findByStockIdOrderByIdAsc(stockId).stream()
                                .filter(item -> {
                                        Double itemQuantity = item.getQuantity();
                                        return itemQuantity != null && itemQuantity > 0.0;
                                })
                .toList();
        double availableQuantity = stockItems.stream()
                                .mapToDouble(item -> {
                                        Double itemQuantity = item.getQuantity();
                                        return itemQuantity == null ? 0.0 : itemQuantity;
                                })
                .sum();

        if (availableQuantity < quantity) {
            throw new IllegalArgumentException(
                    "Quantidade insuficiente no armazém " + stock.getName()
                            + ". Disponível: " + availableQuantity + ".");
        }

        double remainingQuantity = quantity;
        LocalDateTime occurredAt = LocalDateTime.now();
        List<MovementResponseDTO> outputMovements = new ArrayList<>();

        for (StockItem stockItem : stockItems) {
            if (remainingQuantity <= 0.0) {
                break;
            }

            Double itemQuantity = stockItem.getQuantity();
            double removedQuantity = Math.min(itemQuantity == null ? 0.0 : itemQuantity, remainingQuantity);
            stockItem.setQuantity((itemQuantity == null ? 0.0 : itemQuantity) - removedQuantity);
            stockItemRepository.save(stockItem);

            Movement movement = movementRepository.save(new Movement(
                    stockItem.getIngredient(),
                    stock,
                    OperationType.OUTPUT,
                    removedQuantity,
                    stockItem.getIngredient().getType(),
                    "SALE",
                    occurredAt));

            outputMovements.add(new MovementResponseDTO(
                    movement.getId(),
                    movement.getIngredient().getId(),
                    movement.getIngredient().getName(),
                    stock.getId(),
                    stock.getName(),
                    movement.getOperationType(),
                    movement.getQuantity(),
                    movement.getIngredientType(),
                    movement.getResponsible(),
                    movement.getOccurredAt()));

            remainingQuantity -= removedQuantity;
        }

        double remainingStockQuantity = stockItems.stream()
                .mapToDouble(item -> {
                    Double itemQuantity = item.getQuantity();
                    return itemQuantity == null ? 0.0 : itemQuantity;
                })
                .sum();
        if (remainingStockQuantity <= 1e-9) {
            stockItems.stream().filter(item -> {
                                    Double itemQuantity = item.getQuantity();
                                    return itemQuantity != null && itemQuantity <= 1e-9;
                                }).forEach(item -> {
                                        item.setQuantity(0.0);
                                        stockItemRepository.save(item);
                                    });
            if (stock.getType() == IngredientType.DRY) {
                stock.setEmptiedAt(occurredAt);
            }
        }
        stockRepository.save(stock);

        return outputMovements;
    }

    private boolean canAcceptType(Stock stock, IngredientType requestedType, double currentQuantity) {
        if (stock.getType() == null || stock.getType() == requestedType) {
            return true;
        }

        if (currentQuantity > 0.0) {
            return false;
        }

        if (stock.getType() == IngredientType.DRY) {
            return stock.getEmptiedAt() != null && !LocalDateTime.now().isBefore(stock.getEmptiedAt().plusDays(1));
        }

        return true;
    }
}
