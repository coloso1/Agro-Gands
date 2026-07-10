package com.agricola.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que agrupa los indicadores (KPIs) y estadisticas generales
 * mostrados en las tarjetas superiores y la seccion de Estadisticas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasDTO {

    // Tarjetas principales del Dashboard
    private Long totalAplicaciones;
    private Double totalHectareasAplicadas;
    private Long cantidadProductosUtilizados;
    private Long cantidadFundos;
    private Long cantidadLotes;
    private Long aplicacionesDelMes;

    // Seccion Estadisticas
    private Double promedioHectareasAplicadas;
    private String productoMasUtilizado;
    private String fundoConMasAplicaciones;
    private String loteConMasAplicaciones;
    private Double promedioPorDia;
    private Double promedioPorSemana;
    private Double promedioPorMes;
}
