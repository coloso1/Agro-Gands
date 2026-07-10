/**
 * Modulo de filtros dinamicos combinables.
 * Mantiene el estado actual de los filtros y se encarga de poblar
 * los selects a partir de los catalogos que expone el API.
 */
const EstadoFiltros = {
    fundo: '', variedad: '', lote: '', nombreProducto: '', turno: '',
    condicionOt: '', anio: '', mes: '', semana: '',
    fechaInicio: '', fechaFin: '', busqueda: '',
    pagina: 0, tamano: 10, ordenarPor: 'fechaAplicacion', direccion: 'DESC'
};

async function inicializarFiltros() {
    const [fundos, variedades, lotes, productos, turnos, condiciones] = await Promise.all([
        ApiService.obtenerCatalogo('fundos'),
        ApiService.obtenerCatalogo('variedades'),
        ApiService.obtenerCatalogo('lotes'),
        ApiService.obtenerCatalogo('productos'),
        ApiService.obtenerCatalogo('turnos'),
        ApiService.obtenerCatalogo('condiciones')
    ]);

    poblarSelect('filtroFundo', fundos);
    poblarSelect('filtroVariedad', variedades);
    poblarSelect('filtroLote', lotes);
    poblarSelect('filtroProducto', productos);
    poblarSelect('filtroTurno', turnos);
    poblarSelect('filtroCondicion', condiciones);
    poblarAnios();
}

function poblarSelect(idSelect, valores) {
    const select = document.getElementById(idSelect);
    valores.forEach(valor => {
        const option = document.createElement('option');
        option.value = valor;
        option.textContent = valor;
        select.appendChild(option);
    });
}

function poblarAnios() {
    const select = document.getElementById('filtroAnio');
    const anioActual = new Date().getFullYear();
    for (let anio = anioActual; anio >= anioActual - 5; anio--) {
        const option = document.createElement('option');
        option.value = anio;
        option.textContent = anio;
        select.appendChild(option);
    }
}

function leerFiltrosDesdeFormulario() {
    EstadoFiltros.fundo = document.getElementById('filtroFundo').value;
    EstadoFiltros.variedad = document.getElementById('filtroVariedad').value;
    EstadoFiltros.lote = document.getElementById('filtroLote').value;
    EstadoFiltros.nombreProducto = document.getElementById('filtroProducto').value;
    EstadoFiltros.turno = document.getElementById('filtroTurno').value;
    EstadoFiltros.condicionOt = document.getElementById('filtroCondicion').value;
    EstadoFiltros.anio = document.getElementById('filtroAnio').value;
    EstadoFiltros.mes = document.getElementById('filtroMes').value;
    EstadoFiltros.semana = document.getElementById('filtroSemana').value;
    EstadoFiltros.fechaInicio = document.getElementById('filtroFechaInicio').value;
    EstadoFiltros.fechaFin = document.getElementById('filtroFechaFin').value;
    EstadoFiltros.pagina = 0; // al aplicar filtros nuevos, volvemos a la primera pagina
}

function limpiarFiltrosFormulario() {
    ['filtroFundo', 'filtroVariedad', 'filtroLote', 'filtroProducto', 'filtroTurno',
     'filtroCondicion', 'filtroAnio', 'filtroMes'].forEach(id => document.getElementById(id).value = '');
    document.getElementById('filtroSemana').value = '';
    document.getElementById('filtroFechaInicio').value = '';
    document.getElementById('filtroFechaFin').value = '';
    document.getElementById('buscadorGlobal').value = '';
    Object.assign(EstadoFiltros, {
        fundo: '', variedad: '', lote: '', nombreProducto: '', turno: '',
        condicionOt: '', anio: '', mes: '', semana: '',
        fechaInicio: '', fechaFin: '', busqueda: '', pagina: 0
    });
}
