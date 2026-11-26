package vega.desafio.desafio.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import vega.desafio.desafio.enums.IngredientType;
import vega.desafio.desafio.enums.OperationType;

@Entity
public class Movement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Ingredient ingredient;

    @ManyToOne
    private Stock stock;

    @Enumerated(EnumType.STRING)
    private OperationType operationType;

    private Double quantity;

    @Enumerated(EnumType.STRING)
    private IngredientType ingredientType;

    private String responsible;

    private LocalDateTime occurredAt;

    public Movement() {
    }

    public Movement(Ingredient ingredient, Stock stock, OperationType operationType,
            Double quantity, IngredientType ingredientType,
            String responsible, LocalDateTime occurredAt) {
        this.ingredient = ingredient;
        this.stock = stock;
        this.operationType = operationType;
        this.quantity = quantity;
        this.ingredientType = ingredientType;
        this.responsible = responsible;
        this.occurredAt = occurredAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public void setIngredient(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    public Stock getStock() {
        return stock;
    }

    public void setStock(Stock stock) {
        this.stock = stock;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public IngredientType getIngredientType() {
        return ingredientType;
    }

    public void setIngredientType(IngredientType ingredientType) {
        this.ingredientType = ingredientType;
    }

    public String getResponsible() {
        return responsible;
    }

    public void setResponsible(String responsible) {
        this.responsible = responsible;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}
