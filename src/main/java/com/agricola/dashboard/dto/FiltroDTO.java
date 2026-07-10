package com.agricola.dashboard.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * DTO que agrupa todos los posibles filtros combinables que el
 * frontend puede enviar al API REST via query params.
 * Todos los campos son opcionales (nulos = sin filtrar por ese campo).
 */
@Data
public class FiltroDTO {

    private String fundo;
    private String variedad;
    private String lote;
    private String nombreProducto;
    private String turno;
    private String condicionOt;
    private Integer anio;
    private Integer mes;
    private Integer semana;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    // Texto libre del buscador superior (producto, lote, OT o fundo)
    private String busqueda;

    // Paginacion
    private Integer pagina = 0;
    private Integer tamano = 10;

    // Ordenamiento
    private String ordenarPor = "fechaAplicacion";
    private String direccion = "DESC";
}
