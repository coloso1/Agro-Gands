/**
 * Archivo principal de la aplicacion.
 * Orquesta la navegacion entre secciones, la carga inicial de datos
 * y conecta los eventos de filtros, buscador, exportacion e impresion.
 */
document.addEventListener('DOMContentLoaded', async () => {
    inicializarNavegacionSidebar();
    inicializarToggleSidebarMovil();
    inicializarOrdenamiento();
    inicializarEventosFiltros();
    inicializarEventosExportacion();
    inicializarTooltips();

    await inicializarFiltros();
    await refrescarTodo();
});

async function refrescarTodo() {
    await Promise.all([
        cargarKpis(),
        cargarTabla(),
        cargarGraficos()
    ]);
}

async function cargarKpis() {
    try {
        const stats = await ApiService.obtenerEstadisticas(EstadoFiltros);
        document.getElementById('kpiTotalAplicaciones').textContent = stats.totalAplicaciones ?? 0;
        document.getElementById('kpiTotalHectareas').textContent = (stats.totalHectareasAplicadas ?? 0) + ' ha';
        document.getElementById('kpiProductos').textContent = stats.cantidadProductosUtilizados ?? 0;
        document.getElementById('kpiFundos').textContent = stats.cantidadFundos ?? 0;
        document.getElementById('kpiLotes').textContent = stats.cantidadLotes ?? 0;
        document.getElementById('kpiMes').textContent = stats.aplicacionesDelMes ?? 0;

        document.getElementById('statPromedioHa').textContent = (stats.promedioHectareasAplicadas ?? 0) + ' ha';
        document.getElementById('statProductoTop').textContent = stats.productoMasUtilizado ?? '-';
        document.getElementById('statFundoTop').textContent = stats.fundoConMasAplicaciones ?? '-';
        document.getElementById('statLoteTop').textContent = stats.loteConMasAplicaciones ?? '-';
        document.getElementById('statPromedioDia').textContent = stats.promedioPorDia ?? 0;
        document.getElementById('statPromedioSemana').textContent = stats.promedioPorSemana ?? 0;
        document.getElementById('statPromedioMes').textContent = stats.promedioPorMes ?? 0;
    } catch (error) {
        console.error(error);
        mostrarToast('No se pudieron cargar los indicadores.', true);
    }
}

// =========================================================
// NAVEGACION ENTRE SECCIONES (Dashboard / Aplicaciones / etc.)
// =========================================================
function inicializarNavegacionSidebar() {
    document.querySelectorAll('.sidebar .nav-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            document.querySelectorAll('.sidebar .nav-link').forEach(l => l.classList.remove('active'));
            link.classList.add('active');

            document.querySelectorAll('.seccion').forEach(sec => sec.classList.add('d-none'));
            document.getElementById(link.dataset.seccion).classList.remove('d-none');

            // Cerrar sidebar en movil al navegar
            document.getElementById('sidebar').classList.remove('mostrar');
        });
    });
}

function inicializarToggleSidebarMovil() {
    document.getElementById('btnToggleSidebar').addEventListener('click', () => {
        document.getElementById('sidebar').classList.toggle('mostrar');
    });
}

function inicializarTooltips() {
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));
}

// =========================================================
// FILTROS Y BUSCADOR
// =========================================================
function inicializarEventosFiltros() {
    document.getElementById('btnAplicarFiltros').addEventListener('click', async () => {
        leerFiltrosDesdeFormulario();
        await refrescarTodo();
    });

    document.getElementById('btnLimpiarFiltros').addEventListener('click', async () => {
        limpiarFiltrosFormulario();
        await refrescarTodo();
    });

    let temporizadorBusqueda;
    document.getElementById('buscadorGlobal').addEventListener('input', (e) => {
        clearTimeout(temporizadorBusqueda);
        temporizadorBusqueda = setTimeout(async () => {
            EstadoFiltros.busqueda = e.target.value;
            EstadoFiltros.pagina = 0;
            await refrescarTodo();
        }, 400); // debounce para no golpear el API en cada tecla
    });
}

// =========================================================
// EXPORTACION (Excel / PDF / Imprimir)
// =========================================================
function inicializarEventosExportacion() {
    ['btnExportarExcel', 'btnExportarExcel2'].forEach(id =>
        document.getElementById(id)?.addEventListener('click', exportarExcel));
    ['btnExportarPdf', 'btnExportarPdf2'].forEach(id =>
        document.getElementById(id)?.addEventListener('click', exportarPdf));
    ['btnImprimir', 'btnImprimir2'].forEach(id =>
        document.getElementById(id)?.addEventListener('click', () => window.print()));
}

/**
 * Exportacion a Excel usando una tabla HTML servida como .xls,
 * sin depender de librerias externas de pago.
 */
function exportarExcel() {
    const tabla = document.getElementById('tablaAplicaciones').outerHTML;
    const contenido = `
        <html xmlns:x="urn:schemas-microsoft-com:office:excel">
        <head><meta charset="UTF-8"></head>
        <body>${tabla}</body></html>`;
    const blob = new Blob([contenido], { type: 'application/vnd.ms-excel' });
    const enlace = document.createElement('a');
    enlace.href = URL.createObjectURL(blob);
    enlace.download = 'aplicaciones_agricolas.xls';
    enlace.click();
    mostrarToast('Excel exportado correctamente.');
}

/**
 * Exportacion a PDF aprovechando el dialogo de impresion del navegador
 * (el usuario elige "Guardar como PDF" como destino).
 */
function exportarPdf() {
    mostrarToast('Selecciona "Guardar como PDF" en el diálogo de impresión.');
    setTimeout(() => window.print(), 600);
}
