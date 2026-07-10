package com.agricola.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO generico "etiqueta / valor" usado para alimentar cualquier
 * grafico de Chart.js en el frontend (barras, lineas, pie, etc).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GraficoDTO {
    private String etiqueta;
    private Double valor;
}
