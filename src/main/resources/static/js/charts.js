/**
 * Modulo de graficos con Chart.js.
 * Cada grafico se destruye y se vuelve a crear cuando cambian
 * los filtros, para reflejar siempre los datos actuales.
 */
const instanciasGraficos = {};

const COLOR_VERDE = '#1E7A3E';
const PALETA = ['#1E7A3E', '#4CAF6D', '#8BC49A', '#145C2C', '#A8D5B5', '#2E9E52', '#6FBE8A', '#0F4A22'];

function crearOActualizarGrafico(idCanvas, tipo, etiquetas, valores, colorUnico = true) {
    const ctx = document.getElementById(idCanvas);
    if (!ctx) return;

    if (instanciasGraficos[idCanvas]) {
        instanciasGraficos[idCanvas].destroy();
    }

    instanciasGraficos[idCanvas] = new Chart(ctx, {
        type: tipo,
        data: {
            labels: etiquetas,
            datasets: [{
                data: valores,
                backgroundColor: colorUnico ? COLOR_VERDE : PALETA,
                borderColor: colorUnico ? COLOR_VERDE : PALETA,
                borderRadius: tipo === 'bar' ? 6 : 0,
                tension: 0.3
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: { display: tipo === 'pie' || tipo === 'doughnut' }
            },
            scales: (tipo === 'bar' || tipo === 'line') ? {
                y: { beginAtZero: true }
            } : {}
        }
    });
}

async function cargarGraficos() {
    try {
        const [porMes, porFundo, porProducto, haPorFundo, porTurno, productosTop, topLotes] = await Promise.all([
            ApiService.obtenerGrafico('por-mes', EstadoFiltros),
            ApiService.obtenerGrafico('por-fundo', EstadoFiltros),
            ApiService.obtenerGrafico('por-producto', EstadoFiltros),
            ApiService.obtenerGrafico('hectareas-por-fundo', EstadoFiltros),
            ApiService.obtenerGrafico('por-turno', EstadoFiltros),
            ApiService.obtenerGrafico('productos-mas-utilizados', EstadoFiltros),
            ApiService.obtenerGrafico('top-lotes', EstadoFiltros)
        ]);

        crearOActualizarGrafico('chartPorMes', 'line', porMes.map(g => g.etiqueta), porMes.map(g => g.valor));
        crearOActualizarGrafico('chartPorFundo', 'bar', porFundo.map(g => g.etiqueta), porFundo.map(g => g.valor), false);
        crearOActualizarGrafico('chartPorProducto', 'bar', porProducto.map(g => g.etiqueta), porProducto.map(g => g.valor), false);
        crearOActualizarGrafico('chartHectareasPorFundo', 'bar', haPorFundo.map(g => g.etiqueta), haPorFundo.map(g => g.valor));
        crearOActualizarGrafico('chartPorTurno', 'doughnut', porTurno.map(g => g.etiqueta), porTurno.map(g => g.valor), false);
        crearOActualizarGrafico('chartProductosMasUsados', 'bar', productosTop.map(g => g.etiqueta), productosTop.map(g => g.valor), false);
        crearOActualizarGrafico('chartTopLotes', 'bar', topLotes.map(g => g.etiqueta), topLotes.map(g => g.valor));

        // Grafico de la seccion "Productos"
        crearOActualizarGrafico('chartProductosSeccion', 'bar', productosTop.map(g => g.etiqueta), productosTop.map(g => g.valor), false);
    } catch (error) {
        console.error(error);
        mostrarToast('No se pudieron cargar los gráficos.', true);
    }
}
