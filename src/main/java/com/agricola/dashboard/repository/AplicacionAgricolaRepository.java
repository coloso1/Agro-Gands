package com.agricola.dashboard.repository;

import com.agricola.dashboard.entity.AplicacionAgricola;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Repositorio JPA para la entidad AplicacionAgricola.
 *
 * Extiende JpaSpecificationExecutor para permitir construir
 * consultas dinamicas combinables (filtros por fundo, variedad,
 * lote, producto, turno, condicion, fechas, etc.) sin necesidad
 * de escribir un metodo distinto por cada combinacion posible.
 */
public interface AplicacionAgricolaRepository
        extends JpaRepository<AplicacionAgricola, Long>,
                JpaSpecificationExecutor<AplicacionAgricola> {
}
