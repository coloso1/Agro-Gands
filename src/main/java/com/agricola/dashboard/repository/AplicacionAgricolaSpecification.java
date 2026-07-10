package com.agricola.dashboard.repository;

import com.agricola.dashboard.dto.FiltroDTO;
import com.agricola.dashboard.entity.AplicacionAgricola;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Construye dinamicamente una Specification (criteria query) de JPA
 * combinando todos los filtros presentes en el FiltroDTO.
 *
 * Cada filtro es opcional: si el valor viene nulo o vacio, no se
 * agrega ninguna condicion para ese campo. Esto permite que el
 * usuario combine los filtros del frontend en cualquier orden
 * y cantidad (por fundo, variedad, lote, producto, turno,
 * condicion OT, anio, mes, semana, rango de fechas y busqueda libre).
 */
public class AplicacionAgricolaSpecification {

    public static Specification<AplicacionAgricola> conFiltros(FiltroDTO filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (filtro.getFundo() != null && !filtro.getFundo().isBlank()) {
                predicados.add(cb.equal(root.get("fundo"), filtro.getFundo()));
            }
            if (filtro.getVariedad() != null && !filtro.getVariedad().isBlank()) {
                predicados.add(cb.equal(root.get("variedad"), filtro.getVariedad()));
            }
            if (filtro.getLote() != null && !filtro.getLote().isBlank()) {
                predicados.add(cb.equal(root.get("lote"), filtro.getLote()));
            }
            if (filtro.getNombreProducto() != null && !filtro.getNombreProducto().isBlank()) {
                predicados.add(cb.equal(root.get("nombreProducto"), filtro.getNombreProducto()));
            }
            if (filtro.getTurno() != null && !filtro.getTurno().isBlank()) {
                predicados.add(cb.equal(root.get("turno"), filtro.getTurno()));
            }
            if (filtro.getCondicionOt() != null && !filtro.getCondicionOt().isBlank()) {
                predicados.add(cb.equal(root.get("condicionOt"), filtro.getCondicionOt()));
            }
            if (filtro.getAnio() != null) {
                predicados.add(cb.equal(root.get("fechaAplicacionAnio"), filtro.getAnio()));
            }
            if (filtro.getMes() != null) {
                predicados.add(cb.equal(root.get("fechaAplicacionMes"), filtro.getMes()));
            }
            if (filtro.getSemana() != null) {
                predicados.add(cb.equal(root.get("fechaAplicacionSemana"), filtro.getSemana()));
            }
            if (filtro.getFechaInicio() != null) {
                predicados.add(cb.greaterThanOrEqualTo(root.get("fechaAplicacion"), filtro.getFechaInicio()));
            }
            if (filtro.getFechaFin() != null) {
                predicados.add(cb.lessThanOrEqualTo(root.get("fechaAplicacion"), filtro.getFechaFin()));
            }
            if (filtro.getBusqueda() != null && !filtro.getBusqueda().isBlank()) {
                String like = "%" + filtro.getBusqueda().toLowerCase() + "%";
                Predicate porProducto = cb.like(cb.lower(root.get("nombreProducto")), like);
                Predicate porLote = cb.like(cb.lower(root.get("lote")), like);
                Predicate porOt = cb.like(cb.lower(root.get("ordenTrabajo")), like);
                Predicate porFundo = cb.like(cb.lower(root.get("fundo")), like);
                predicados.add(cb.or(porProducto, porLote, porOt, porFundo));
            }

            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }
}
