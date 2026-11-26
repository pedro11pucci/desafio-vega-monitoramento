package vega.desafio.desafio.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import vega.desafio.desafio.enums.IngredientType;

@Entity
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private IngredientType type;

    private LocalDateTime lastTypeChange;

    private LocalDateTime emptiedAt;

    public Stock() {
    }

    public Stock(String name, IngredientType type, LocalDateTime lastTypeChange) {
        this.name = name;
        this.type = type;
        this.lastTypeChange = lastTypeChange;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public IngredientType getType() {
        return type;
    }

    public void setType(IngredientType type) {
        this.type = type;
    }

    public LocalDateTime getLastTypeChange() {
        return lastTypeChange;
    }

    public void setLastTypeChange(LocalDateTime lastTypeChange) {
        this.lastTypeChange = lastTypeChange;
    }

    public LocalDateTime getEmptiedAt() {
        return emptiedAt;
    }

    public void setEmptiedAt(LocalDateTime emptiedAt) {
        this.emptiedAt = emptiedAt;
    }
}
