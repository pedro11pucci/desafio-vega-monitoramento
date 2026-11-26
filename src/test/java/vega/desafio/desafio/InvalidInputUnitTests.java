package vega.desafio.desafio;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import vega.desafio.desafio.controllers.StockController;
import vega.desafio.desafio.dtos.IngredientRequestDTO;
import vega.desafio.desafio.enums.IngredientType;
import vega.desafio.desafio.repositories.IngredientRepository;
import vega.desafio.desafio.repositories.MovementRepository;
import vega.desafio.desafio.repositories.StockItemRepository;
import vega.desafio.desafio.repositories.StockRepository;
import vega.desafio.desafio.services.IngredientService;
import vega.desafio.desafio.services.MovementService;
import vega.desafio.desafio.services.StockService;

class InvalidInputUnitTests {

    private IngredientRepository ingredientRepository;
    private MovementRepository movementRepository;
    private StockItemRepository stockItemRepository;
    private StockRepository stockRepository;
    private IngredientService ingredientService;
    private StockService stockService;

    @BeforeEach
    void setUp() {
        ingredientRepository = mock(IngredientRepository.class);
        movementRepository = mock(MovementRepository.class);
        stockItemRepository = mock(StockItemRepository.class);
        stockRepository = mock(StockRepository.class);
        ingredientService = new IngredientService(
                ingredientRepository,
                stockRepository,
                movementRepository,
                stockItemRepository);
        stockService = new StockService(stockRepository, movementRepository, stockItemRepository);
    }

    @Test
    void rejectsIngredientWithInvalidType() {
        IngredientRequestDTO request = new IngredientRequestDTO("Arroz", null, 2.0, 1L, "Ana");

        assertThrows(IllegalArgumentException.class, () -> ingredientService.storeIngredient(request));
    }

    @Test
    void rejectsIngredientWithInvalidQuantity() {
        IngredientRequestDTO request = new IngredientRequestDTO("Arroz", IngredientType.DRY, 0.0, 1L, "Ana");

        assertThrows(IllegalArgumentException.class, () -> ingredientService.storeIngredient(request));
    }

    @Test
    void rejectsIngredientForUnknownStock() {
        when(stockRepository.findById(99L)).thenReturn(Optional.empty());
        IngredientRequestDTO request = new IngredientRequestDTO("Arroz", IngredientType.DRY, 2.0, 99L, "Ana");

        assertThrows(IllegalArgumentException.class, () -> ingredientService.storeIngredient(request));
    }

    @Test
    void rejectsIngredientWithInvalidResponsible() {
        IngredientRequestDTO request = new IngredientRequestDTO("Arroz", IngredientType.DRY, 2.0, 1L, " ");

        assertThrows(IllegalArgumentException.class, () -> ingredientService.storeIngredient(request));
    }

    @Test
    void rejectsIngredientWithInvalidName() {
        IngredientRequestDTO request = new IngredientRequestDTO(" ", IngredientType.DRY, 2.0, 1L, "Ana");

        assertThrows(IllegalArgumentException.class, () -> ingredientService.storeIngredient(request));
    }

    @Test
    void rejectsLookupForUnknownIngredientId() {
        when(ingredientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> ingredientService.getIngredientById(99L));
    }

    @Test
    void rejectsAvailableStockSearchWithInvalidQuantityOrType() {
        assertThrows(IllegalArgumentException.class,
                () -> stockService.getAvailableStocks(0.0, IngredientType.DRY));
        assertThrows(IllegalArgumentException.class,
                () -> stockService.getAvailableStocks(2.0, null));
    }

    @Test
    void rejectsSaleSearchWithInvalidType() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(
                new StockController(stockService)).build();

        mockMvc.perform(get("/stocks/available_for_sale").param("tipo", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMovementSearchWithInvalidSortAndOrder() {
        MovementService service = new MovementService(movementRepository);

        assertThrows(IllegalArgumentException.class, () -> service.getAllMovements("name", "asc"));
        assertThrows(IllegalArgumentException.class, () -> service.getAllMovements("date", "up"));
    }

    @Test
    void rejectsOutputFromUnknownStock() {
        when(stockRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> stockService.outputStock(99L, 1.0));
    }

    @Test
    void rejectsOutputWithInvalidQuantity() {
        assertThrows(IllegalArgumentException.class, () -> stockService.outputStock(1L, 0.0));
    }
}
