package vega.desafio.desafio.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import vega.desafio.desafio.entities.Ingredient;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
}
