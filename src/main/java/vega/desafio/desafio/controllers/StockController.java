package vega.desafio.desafio.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import vega.desafio.desafio.dtos.MovementResponseDTO;
import vega.desafio.desafio.dtos.StockResponseDTO;
import vega.desafio.desafio.dtos.StockSaleResponseDTO;
import vega.desafio.desafio.enums.IngredientType;
import vega.desafio.desafio.services.StockService;

@RestController
@RequestMapping("/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public List<StockResponseDTO> getAllStocks() {
        return stockService.getAllStocks();
    }

    @GetMapping("/available")
    public List<StockResponseDTO> getAvailableStocks(
            @RequestParam("quantidade") Double quantidade,
            @RequestParam("tipo") IngredientType tipo) {
        return stockService.getAvailableStocks(quantidade, tipo);
    }

    @GetMapping("/available_for_sale")
    public List<StockSaleResponseDTO> getAvailableStocksForSale(
            @RequestParam(value = "tipo", required = false) IngredientType tipo) {
        return stockService.getAvailableStocksForSale(tipo);
    }

    @PostMapping("/{id}/output")
    @ResponseStatus(HttpStatus.CREATED)
    public List<MovementResponseDTO> outputStock(
            @PathVariable Long id,
            @RequestParam("quantity") Double quantity) {
        return stockService.outputStock(id, quantity);
    }
}
