package com.agricola.dashboard.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Entidad que representa un registro de aplicacion agricola.
 * Mapea la tabla "aplicaciones_agricolas" en MySQL.
 *
 * Contiene toda la informacion operativa de una aplicacion:
 * fundo, variedad, lote, producto utilizado, fechas de aplicacion
 * y retiro, hectareas aplicadas, turno y condicion de la orden de trabajo.
 */
@Entity
@Table(name = "aplicaciones_agricolas", indexes = {
        @Index(name = "idx_fundo", columnList = "fundo"),
        @Index(name = "idx_variedad", columnList = "variedad"),
        @Index(name = "idx_lote", columnList = "lote"),
        @Index(name = "idx_producto", columnList = "nombre_producto"),
        @Index(name = "idx_fecha_aplicacion", columnList = "fecha_aplicacion"),
        @Index(name = "idx_fecha_retiro", columnList = "fecha_retiro"),
        @Index(name = "idx_turno", columnList = "turno"),
        @Index(name = "idx_condicion_ot", columnList = "condicion_ot")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AplicacionAgricola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "fundo", length = 100, nullable = false)
    private String fundo;

    @Column(name = "variedad", length = 100)
    private String variedad;

    @Column(name = "lote", length = 50)
    private String lote;

    @Column(name = "numero_aplicacion")
    private Integer numeroAplicacion;

    @Column(name = "fecha_retiro")
    private LocalDate fechaRetiro;

    @Column(name = "fecha_aplicacion")
    private LocalDate fechaAplicacion;

    @Column(name = "estado_ot", length = 50)
    private String estadoOt;

    @Column(name = "orden_trabajo", length = 50)
    private String ordenTrabajo;

    @Column(name = "nombre_producto", length = 150)
    private String nombreProducto;

    @Column(name = "total_producto")
    private Double totalProducto;

    @Column(name = "mojamiento")
    private Double mojamiento;

    @Column(name = "um", length = 20)
    private String um;

    @Column(name = "fecha_aplicacion_anio")
    private Integer fechaAplicacionAnio;

    @Column(name = "fecha_aplicacion_mes")
    private Integer fechaAplicacionMes;

    @Column(name = "fecha_aplicacion_semana")
    private Integer fechaAplicacionSemana;

    @Column(name = "fecha_aplicacion_dia_semana", length = 20)
    private String fechaAplicacionDiaSemana;

    @Column(name = "fecha_aplicacion_dia")
    private Integer fechaAplicacionDia;

    @Column(name = "fecha_retiro_anio")
    private Integer fechaRetiroAnio;

    @Column(name = "fecha_retiro_trimestre")
    private Integer fechaRetiroTrimestre;

    @Column(name = "fecha_retiro_mes")
    private Integer fechaRetiroMes;

    @Column(name = "fecha_retiro_semana")
    private Integer fechaRetiroSemana;

    @Column(name = "fecha_retiro_dia_semana", length = 20)
    private String fechaRetiroDiaSemana;

    @Column(name = "fecha_plan_dia")
    private LocalDate fechaPlanDia;

    @Column(name = "ha_aplicadas")
    private Double haAplicadas;

    @Column(name = "turno", length = 30)
    private String turno;

    @Column(name = "condicion_ot", length = 50)
    private String condicionOt;
}
