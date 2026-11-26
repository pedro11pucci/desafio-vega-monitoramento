package vega.desafio.desafio.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import vega.desafio.desafio.entities.Movement;

public interface MovementRepository extends JpaRepository<Movement, Long> {
}
