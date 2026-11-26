package vega.desafio.desafio.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import vega.desafio.desafio.entities.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {
}
