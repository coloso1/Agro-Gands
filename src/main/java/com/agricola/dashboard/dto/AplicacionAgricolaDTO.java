package com.agricola.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO de salida para exponer los datos de una aplicacion agricola
 * a traves del API REST, evitando exponer directamente la entidad JPA.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AplicacionAgricolaDTO {

    private Long id;
    private String fundo;
    private String variedad;
    private String lote;
    private Integer numeroAplicacion;
    private LocalDate fechaRetiro;
    private LocalDate fechaAplicacion;
    private String estadoOt;
    private String ordenTrabajo;
    private String nombreProducto;
    private Double totalProducto;
    private Double mojamiento;
    private String um;
    private Integer fechaAplicacionAnio;
    private Integer fechaAplicacionMes;
    private Integer fechaAplicacionSemana;
    private String fechaAplicacionDiaSemana;
    private Integer fechaAplicacionDia;
    private Integer fechaRetiroAnio;
    private Integer fechaRetiroTrimestre;
    private Integer fechaRetiroMes;
    private Integer fechaRetiroSemana;
    private String fechaRetiroDiaSemana;
    private LocalDate fechaPlanDia;
    private Double haAplicadas;
    private String turno;
    private String condicionOt;
}
