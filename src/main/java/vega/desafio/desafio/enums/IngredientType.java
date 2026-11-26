package vega.desafio.desafio.enums;

public enum IngredientType {
    DRY(600.00),
    LIQUID(500.00),
    REFRIGERATED(400.00);

    private final Double capacity;

    IngredientType(Double capacity) {
        this.capacity = capacity;
    }

    public Double getCapacity() {
        return capacity;
    }
}
