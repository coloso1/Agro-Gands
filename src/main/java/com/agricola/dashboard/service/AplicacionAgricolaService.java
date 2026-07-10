package com.agricola.dashboard.service;

import com.agricola.dashboard.dto.AplicacionAgricolaDTO;
import com.agricola.dashboard.dto.EstadisticasDTO;
import com.agricola.dashboard.dto.FiltroDTO;
import com.agricola.dashboard.dto.GraficoDTO;
import com.agricola.dashboard.entity.AplicacionAgricola;
import com.agricola.dashboard.repository.AplicacionAgricolaRepository;
import com.agricola.dashboard.repository.AplicacionAgricolaSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Capa de servicio: contiene toda la logica de negocio del dashboard.
 * Se encarga de aplicar filtros dinamicos, paginar/ordenar resultados,
 * calcular indicadores (KPIs), estadisticas y preparar los datos
 * agregados que consumen los graficos de Chart.js en el frontend.
 */
@Service
@RequiredArgsConstructor
public class AplicacionAgricolaService {

    private final AplicacionAgricolaRepository repository;

    // =====================================================
    // CONSULTA PRINCIPAL CON FILTROS DINAMICOS + PAGINACION
    // =====================================================
    public Page<AplicacionAgricolaDTO> buscarConFiltros(FiltroDTO filtro) {
        Specification<AplicacionAgricola> spec = AplicacionAgricolaSpecification.conFiltros(filtro);

        Sort.Direction direccion = "ASC".equalsIgnoreCase(filtro.getDireccion())
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        PageRequest pageRequest = PageRequest.of(
                filtro.getPagina() != null ? filtro.getPagina() : 0,
                filtro.getTamano() != null ? filtro.getTamano() : 10,
                Sort.by(direccion, filtro.getOrdenarPor() != null ? filtro.getOrdenarPor() : "fechaAplicacion")
        );

        return repository.findAll(spec, pageRequest).map(this::toDTO);
    }

    // Lista completa filtrada (sin paginar), usada para graficos/estadisticas/export
    public List<AplicacionAgricola> listarTodoFiltrado(FiltroDTO filtro) {
        Specification<AplicacionAgricola> spec = AplicacionAgricolaSpecification.conFiltros(filtro);
        return repository.findAll(spec);
    }

    public AplicacionAgricolaDTO obtenerPorId(Long id) {
        return repository.findById(id).map(this::toDTO).orElse(null);
    }

    public AplicacionAgricolaDTO crear(AplicacionAgricola aplicacion) {
        return toDTO(repository.save(aplicacion));
    }

    public AplicacionAgricolaDTO actualizar(Long id, AplicacionAgricola datos) {
        return repository.findById(id).map(existente -> {
            datos.setId(id);
            return toDTO(repository.save(datos));
        }).orElse(null);
    }

    public boolean eliminar(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    // =====================================================
    // VALORES UNICOS PARA POBLAR LOS SELECTS DE FILTROS
    // =====================================================
    public List<String> obtenerFundos() {
        return repository.findAll().stream().map(AplicacionAgricola::getFundo)
                .filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> obtenerVariedades() {
        return repository.findAll().stream().map(AplicacionAgricola::getVariedad)
                .filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> obtenerLotes() {
        return repository.findAll().stream().map(AplicacionAgricola::getLote)
                .filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> obtenerProductos() {
        return repository.findAll().stream().map(AplicacionAgricola::getNombreProducto)
                .filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> obtenerTurnos() {
        return repository.findAll().stream().map(AplicacionAgricola::getTurno)
                .filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> obtenerCondiciones() {
        return repository.findAll().stream().map(AplicacionAgricola::getCondicionOt)
                .filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
    }

    // =====================================================
    // KPIs / TARJETAS DEL DASHBOARD
    // =====================================================
    public EstadisticasDTO calcularEstadisticas(FiltroDTO filtro) {
        List<AplicacionAgricola> datos = listarTodoFiltrado(filtro);

        long totalAplicaciones = datos.size();
        double totalHectareas = datos.stream().mapToDouble(a -> nz(a.getHaAplicadas())).sum();
        long productosUnicos = datos.stream().map(AplicacionAgricola::getNombreProducto)
                .filter(Objects::nonNull).distinct().count();
        long fundosUnicos = datos.stream().map(AplicacionAgricola::getFundo)
                .filter(Objects::nonNull).distinct().count();
        long lotesUnicos = datos.stream().map(AplicacionAgricola::getLote)
                .filter(Objects::nonNull).distinct().count();

        LocalDate hoy = LocalDate.now();
        long aplicacionesDelMes = datos.stream()
                .filter(a -> a.getFechaAplicacion() != null
                        && a.getFechaAplicacion().getMonthValue() == hoy.getMonthValue()
                        && a.getFechaAplicacion().getYear() == hoy.getYear())
                .count();

        double promedioHa = totalAplicaciones > 0 ? totalHectareas / totalAplicaciones : 0.0;

        String productoMasUsado = datos.stream()
                .filter(a -> a.getNombreProducto() != null)
                .collect(Collectors.groupingBy(AplicacionAgricola::getNombreProducto, Collectors.counting()))
                .entrySet().stream().max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse("N/A");

        String fundoTop = datos.stream()
                .filter(a -> a.getFundo() != null)
                .collect(Collectors.groupingBy(AplicacionAgricola::getFundo, Collectors.counting()))
                .entrySet().stream().max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse("N/A");

        String loteTop = datos.stream()
                .filter(a -> a.getLote() != null)
                .collect(Collectors.groupingBy(AplicacionAgricola::getLote, Collectors.counting()))
                .entrySet().stream().max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse("N/A");

        long diasUnicos = datos.stream().map(AplicacionAgricola::getFechaAplicacion)
                .filter(Objects::nonNull).distinct().count();
        long semanasUnicas = datos.stream().map(AplicacionAgricola::getFechaAplicacionSemana)
                .filter(Objects::nonNull).distinct().count();
        long mesesUnicos = datos.stream().map(AplicacionAgricola::getFechaAplicacionMes)
                .filter(Objects::nonNull).distinct().count();

        double promedioDia = diasUnicos > 0 ? (double) totalAplicaciones / diasUnicos : 0.0;
        double promedioSemana = semanasUnicas > 0 ? (double) totalAplicaciones / semanasUnicas : 0.0;
        double promedioMes = mesesUnicos > 0 ? (double) totalAplicaciones / mesesUnicos : 0.0;

        return EstadisticasDTO.builder()
                .totalAplicaciones(totalAplicaciones)
                .totalHectareasAplicadas(redondear(totalHectareas))
                .cantidadProductosUtilizados(productosUnicos)
                .cantidadFundos(fundosUnicos)
                .cantidadLotes(lotesUnicos)
                .aplicacionesDelMes(aplicacionesDelMes)
                .promedioHectareasAplicadas(redondear(promedioHa))
                .productoMasUtilizado(productoMasUsado)
                .fundoConMasAplicaciones(fundoTop)
                .loteConMasAplicaciones(loteTop)
                .promedioPorDia(redondear(promedioDia))
                .promedioPorSemana(redondear(promedioSemana))
                .promedioPorMes(redondear(promedioMes))
                .build();
    }

    // =====================================================
    // DATOS AGREGADOS PARA CADA GRAFICO DE CHART.JS
    // =====================================================
    public List<GraficoDTO> aplicacionesPorMes(FiltroDTO filtro) {
        List<AplicacionAgricola> datos = listarTodoFiltrado(filtro);
        Map<String, Long> agrupado = datos.stream()
                .filter(a -> a.getFechaAplicacionAnio() != null && a.getFechaAplicacionMes() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getFechaAplicacionAnio() + "-" + String.format("%02d", a.getFechaAplicacionMes()),
                        TreeMap::new, Collectors.counting()));
        return toGraficoList(agrupado);
    }

    public List<GraficoDTO> aplicacionesPorFundo(FiltroDTO filtro) {
        return agruparYContar(listarTodoFiltrado(filtro), AplicacionAgricola::getFundo);
    }

    public List<GraficoDTO> aplicacionesPorProducto(FiltroDTO filtro) {
        return agruparYContar(listarTodoFiltrado(filtro), AplicacionAgricola::getNombreProducto);
    }

    public List<GraficoDTO> hectareasPorFundo(FiltroDTO filtro) {
        List<AplicacionAgricola> datos = listarTodoFiltrado(filtro);
        Map<String, Double> agrupado = datos.stream()
                .filter(a -> a.getFundo() != null)
                .collect(Collectors.groupingBy(AplicacionAgricola::getFundo,
                        Collectors.summingDouble(a -> nz(a.getHaAplicadas()))));
        return agrupado.entrySet().stream()
                .map(e -> new GraficoDTO(e.getKey(), redondear(e.getValue())))
                .sorted((a, b) -> Double.compare(b.getValor(), a.getValor()))
                .collect(Collectors.toList());
    }

    public List<GraficoDTO> aplicacionesPorTurno(FiltroDTO filtro) {
        return agruparYContar(listarTodoFiltrado(filtro), AplicacionAgricola::getTurno);
    }

    public List<GraficoDTO> productosMasUtilizados(FiltroDTO filtro) {
        return agruparYContar(listarTodoFiltrado(filtro), AplicacionAgricola::getNombreProducto)
                .stream().limit(10).collect(Collectors.toList());
    }

    public List<GraficoDTO> topLotes(FiltroDTO filtro) {
        return agruparYContar(listarTodoFiltrado(filtro), AplicacionAgricola::getLote)
                .stream().limit(10).collect(Collectors.toList());
    }

    // =====================================================
    // HELPERS PRIVADOS
    // =====================================================
    private List<GraficoDTO> agruparYContar(List<AplicacionAgricola> datos,
                                             java.util.function.Function<AplicacionAgricola, String> clasificador) {
        Map<String, Long> agrupado = datos.stream()
                .filter(a -> clasificador.apply(a) != null)
                .collect(Collectors.groupingBy(clasificador, Collectors.counting()));
        return agrupado.entrySet().stream()
                .map(e -> new GraficoDTO(e.getKey(), e.getValue().doubleValue()))
                .sorted((a, b) -> Double.compare(b.getValor(), a.getValor()))
                .collect(Collectors.toList());
    }

    private List<GraficoDTO> toGraficoList(Map<String, Long> mapa) {
        return mapa.entrySet().stream()
                .map(e -> new GraficoDTO(e.getKey(), e.getValue().doubleValue()))
                .collect(Collectors.toList());
    }

    private double nz(Double valor) {
        return valor != null ? valor : 0.0;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private AplicacionAgricolaDTO toDTO(AplicacionAgricola a) {
        return new AplicacionAgricolaDTO(
                a.getId(), a.getFundo(), a.getVariedad(), a.getLote(), a.getNumeroAplicacion(),
                a.getFechaRetiro(), a.getFechaAplicacion(), a.getEstadoOt(), a.getOrdenTrabajo(),
                a.getNombreProducto(), a.getTotalProducto(), a.getMojamiento(), a.getUm(),
                a.getFechaAplicacionAnio(), a.getFechaAplicacionMes(), a.getFechaAplicacionSemana(),
                a.getFechaAplicacionDiaSemana(), a.getFechaAplicacionDia(), a.getFechaRetiroAnio(),
                a.getFechaRetiroTrimestre(), a.getFechaRetiroMes(), a.getFechaRetiroSemana(),
                a.getFechaRetiroDiaSemana(), a.getFechaPlanDia(), a.getHaAplicadas(), a.getTurno(),
                a.getCondicionOt()
        );
    }
}
