package vega.desafio.desafio.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import vega.desafio.desafio.dtos.IngredientRequestDTO;
import vega.desafio.desafio.dtos.IngredientStockResponseDTO;
import vega.desafio.desafio.dtos.IngredientVolumeDTO;
import vega.desafio.desafio.dtos.MovementResponseDTO;
import vega.desafio.desafio.services.IngredientService;

@RestController
@RequestMapping("/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovementResponseDTO storeIngredient(@RequestBody IngredientRequestDTO request) {
        return ingredientService.storeIngredient(request);
    }

    @GetMapping("/volume")
    public List<IngredientVolumeDTO> getIngredientVolumes() {
        return ingredientService.getIngredientVolumes();
    }

    @GetMapping("/{id}")
    public IngredientStockResponseDTO getIngredientById(@PathVariable Long id) {
        return ingredientService.getIngredientById(id);
    }
}
