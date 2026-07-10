package com.agricola.dashboard.controller;

import com.agricola.dashboard.dto.AplicacionAgricolaDTO;
import com.agricola.dashboard.dto.EstadisticasDTO;
import com.agricola.dashboard.dto.FiltroDTO;
import com.agricola.dashboard.dto.GraficoDTO;
import com.agricola.dashboard.entity.AplicacionAgricola;
import com.agricola.dashboard.service.AplicacionAgricolaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST del Dashboard de Aplicaciones Agricolas.
 *
 * Expone todos los endpoints consumidos por el frontend (fetch API):
 * listado con filtros dinamicos combinables, CRUD basico, catalogos
 * para poblar los selects de filtros, KPIs/estadisticas y los datos
 * agregados que alimentan cada grafico de Chart.js.
 *
 * Todas las rutas cuelgan de /api/aplicaciones
 */
@RestController
@RequestMapping("/api/aplicaciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AplicacionAgricolaController {

    private final AplicacionAgricolaService service;

    // =====================================================
    // LISTADO PRINCIPAL CON FILTROS DINAMICOS + PAGINACION
    // =====================================================
    @GetMapping
    public ResponseEntity<Page<AplicacionAgricolaDTO>> listar(
            @RequestParam(required = false) String fundo,
            @RequestParam(required = false) String variedad,
            @RequestParam(required = false) String lote,
            @RequestParam(required = false) String nombreProducto,
            @RequestParam(required = false) String turno,
            @RequestParam(required = false) String condicionOt,
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer semana,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "0") Integer pagina,
            @RequestParam(defaultValue = "10") Integer tamano,
            @RequestParam(defaultValue = "fechaAplicacion") String ordenarPor,
            @RequestParam(defaultValue = "DESC") String direccion
    ) {
        FiltroDTO filtro = construirFiltro(fundo, variedad, lote, nombreProducto, turno, condicionOt,
                anio, mes, semana, fechaInicio, fechaFin, busqueda, pagina, tamano, ordenarPor, direccion);
        return ResponseEntity.ok(service.buscarConFiltros(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AplicacionAgricolaDTO> obtenerPorId(@PathVariable Long id) {
        AplicacionAgricolaDTO dto = service.obtenerPorId(id);
        return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<AplicacionAgricolaDTO> crear(@RequestBody AplicacionAgricola aplicacion) {
        return ResponseEntity.ok(service.crear(aplicacion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AplicacionAgricolaDTO> actualizar(@PathVariable Long id,
                                                             @RequestBody AplicacionAgricola aplicacion) {
        AplicacionAgricolaDTO actualizado = service.actualizar(id, aplicacion);
        return actualizado != null ? ResponseEntity.ok(actualizado) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // =====================================================
    // CATALOGOS PARA POBLAR LOS SELECTS DE FILTROS
    // =====================================================
    @GetMapping("/catalogos/fundos")
    public ResponseEntity<List<String>> catalogoFundos() {
        return ResponseEntity.ok(service.obtenerFundos());
    }

    @GetMapping("/catalogos/variedades")
    public ResponseEntity<List<String>> catalogoVariedades() {
        return ResponseEntity.ok(service.obtenerVariedades());
    }

    @GetMapping("/catalogos/lotes")
    public ResponseEntity<List<String>> catalogoLotes() {
        return ResponseEntity.ok(service.obtenerLotes());
    }

    @GetMapping("/catalogos/productos")
    public ResponseEntity<List<String>> catalogoProductos() {
        return ResponseEntity.ok(service.obtenerProductos());
    }

    @GetMapping("/catalogos/turnos")
    public ResponseEntity<List<String>> catalogoTurnos() {
        return ResponseEntity.ok(service.obtenerTurnos());
    }

    @GetMapping("/catalogos/condiciones")
    public ResponseEntity<List<String>> catalogoCondiciones() {
        return ResponseEntity.ok(service.obtenerCondiciones());
    }

    // =====================================================
    // ESTADISTICAS / KPIs (tarjetas superiores y seccion Estadisticas)
    // =====================================================
    @GetMapping("/estadisticas")
    public ResponseEntity<EstadisticasDTO> estadisticas(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.calcularEstadisticas(filtro));
    }

    // =====================================================
    // DATOS PARA GRAFICOS (Chart.js)
    // =====================================================
    @GetMapping("/graficos/por-mes")
    public ResponseEntity<List<GraficoDTO>> graficoPorMes(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.aplicacionesPorMes(filtro));
    }

    @GetMapping("/graficos/por-fundo")
    public ResponseEntity<List<GraficoDTO>> graficoPorFundo(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.aplicacionesPorFundo(filtro));
    }

    @GetMapping("/graficos/por-producto")
    public ResponseEntity<List<GraficoDTO>> graficoPorProducto(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.aplicacionesPorProducto(filtro));
    }

    @GetMapping("/graficos/hectareas-por-fundo")
    public ResponseEntity<List<GraficoDTO>> graficoHectareasPorFundo(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.hectareasPorFundo(filtro));
    }

    @GetMapping("/graficos/por-turno")
    public ResponseEntity<List<GraficoDTO>> graficoPorTurno(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.aplicacionesPorTurno(filtro));
    }

    @GetMapping("/graficos/productos-mas-utilizados")
    public ResponseEntity<List<GraficoDTO>> graficoProductosMasUtilizados(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.productosMasUtilizados(filtro));
    }

    @GetMapping("/graficos/top-lotes")
    public ResponseEntity<List<GraficoDTO>> graficoTopLotes(@ModelAttribute FiltroDTO filtro) {
        return ResponseEntity.ok(service.topLotes(filtro));
    }

    // =====================================================
    // HELPER: arma el FiltroDTO a partir de los query params
    // =====================================================
    private FiltroDTO construirFiltro(String fundo, String variedad, String lote, String nombreProducto,
                                       String turno, String condicionOt, Integer anio, Integer mes, Integer semana,
                                       LocalDate fechaInicio, LocalDate fechaFin, String busqueda,
                                       Integer pagina, Integer tamano, String ordenarPor, String direccion) {
        FiltroDTO filtro = new FiltroDTO();
        filtro.setFundo(fundo);
        filtro.setVariedad(variedad);
        filtro.setLote(lote);
        filtro.setNombreProducto(nombreProducto);
        filtro.setTurno(turno);
        filtro.setCondicionOt(condicionOt);
        filtro.setAnio(anio);
        filtro.setMes(mes);
        filtro.setSemana(semana);
        filtro.setFechaInicio(fechaInicio);
        filtro.setFechaFin(fechaFin);
        filtro.setBusqueda(busqueda);
        filtro.setPagina(pagina);
        filtro.setTamano(tamano);
        filtro.setOrdenarPor(ordenarPor);
        filtro.setDireccion(direccion);
        return filtro;
    }
}
