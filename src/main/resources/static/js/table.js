/**
 * Modulo de la tabla de aplicaciones: renderizado de filas,
 * paginacion, ordenamiento por columna y modal de detalle.
 */
let paginaActualData = null;

async function cargarTabla() {
    try {
        const data = await ApiService.obtenerAplicaciones(EstadoFiltros);
        paginaActualData = data;
        renderizarFilas(data.content);
        renderizarPaginacion(data);
    } catch (error) {
        console.error(error);
        mostrarToast('No se pudo cargar el listado de aplicaciones.', true);
    }
}

function renderizarFilas(lista) {
    const cuerpo = document.getElementById('cuerpoTablaAplicaciones');
    cuerpo.innerHTML = '';

    if (!lista || lista.length === 0) {
        cuerpo.innerHTML = `<tr><td colspan="10" class="text-center text-muted py-4">
            No se encontraron registros con los filtros aplicados.</td></tr>`;
        return;
    }

    lista.forEach(item => {
        const fila = document.createElement('tr');
        fila.dataset.id = item.id;
        const badgeClase = item.condicionOt === 'Ejecutada' ? 'badge-condicion-ejecutada' : 'badge-condicion-pendiente';
        fila.innerHTML = `
            <td>${formatearFecha(item.fechaAplicacion)}</td>
            <td>${item.fundo ?? '-'}</td>
            <td>${item.variedad ?? '-'}</td>
            <td>${item.lote ?? '-'}</td>
            <td>${item.numeroAplicacion ?? '-'}</td>
            <td>${item.nombreProducto ?? '-'}</td>
            <td>${item.haAplicadas ?? '-'}</td>
            <td>${item.turno ?? '-'}</td>
            <td>${item.ordenTrabajo ?? '-'}</td>
            <td><span class="badge ${badgeClase}">${item.condicionOt ?? '-'}</span></td>
        `;
        fila.addEventListener('click', () => abrirModalDetalle(item));
        cuerpo.appendChild(fila);
    });
}

function renderizarPaginacion(data) {
    const contenedor = document.getElementById('paginacionTabla');
    contenedor.innerHTML = '';

    const totalPaginas = data.totalPages ?? 1;
    const paginaActual = data.number ?? 0;

    const crearItem = (texto, pagina, deshabilitado, activo) => {
        const li = document.createElement('li');
        li.className = `page-item ${deshabilitado ? 'disabled' : ''} ${activo ? 'active' : ''}`;
        li.innerHTML = `<a class="page-link" href="#">${texto}</a>`;
        li.addEventListener('click', (e) => {
            e.preventDefault();
            if (!deshabilitado) {
                EstadoFiltros.pagina = pagina;
                cargarTabla();
            }
        });
        return li;
    };

    contenedor.appendChild(crearItem('«', paginaActual - 1, paginaActual === 0, false));

    const inicio = Math.max(0, paginaActual - 2);
    const fin = Math.min(totalPaginas - 1, paginaActual + 2);
    for (let i = inicio; i <= fin; i++) {
        contenedor.appendChild(crearItem(i + 1, i, false, i === paginaActual));
    }

    contenedor.appendChild(crearItem('»', paginaActual + 1, paginaActual >= totalPaginas - 1, false));
}

function abrirModalDetalle(item) {
    const contenedor = document.getElementById('contenidoModalDetalle');
    const campos = [
        ['Fundo', item.fundo], ['Variedad', item.variedad], ['Lote', item.lote],
        ['N° Aplicación', item.numeroAplicacion], ['Fecha Aplicación', formatearFecha(item.fechaAplicacion)],
        ['Fecha Retiro', formatearFecha(item.fechaRetiro)], ['Estado OT', item.estadoOt],
        ['Orden de Trabajo', item.ordenTrabajo], ['Producto', item.nombreProducto],
        ['Total Producto', item.totalProducto], ['Mojamiento', item.mojamiento], ['UM', item.um],
        ['Hectáreas Aplicadas', item.haAplicadas], ['Turno', item.turno], ['Condición OT', item.condicionOt],
        ['Año Aplicación', item.fechaAplicacionAnio], ['Mes Aplicación', item.fechaAplicacionMes],
        ['Semana Aplicación', item.fechaAplicacionSemana], ['Día Semana Aplicación', item.fechaAplicacionDiaSemana],
        ['Trimestre Retiro', item.fechaRetiroTrimestre], ['Semana Retiro', item.fechaRetiroSemana]
    ];

    contenedor.innerHTML = campos.map(([etiqueta, valor]) => `
        <div class="col-6 col-md-4">
            <div class="small text-muted">${etiqueta}</div>
            <div class="fw-semibold">${valor ?? '-'}</div>
        </div>
    `).join('');

    const modal = new bootstrap.Modal(document.getElementById('modalDetalle'));
    modal.show();
}

function formatearFecha(fechaIso) {
    if (!fechaIso) return '-';
    const [anio, mes, dia] = fechaIso.split('-');
    return `${dia}/${mes}/${anio}`;
}

function inicializarOrdenamiento() {
    document.querySelectorAll('#tablaAplicaciones th.ordenable').forEach(th => {
        th.addEventListener('click', () => {
            const campo = th.dataset.campo;
            if (EstadoFiltros.ordenarPor === campo) {
                EstadoFiltros.direccion = EstadoFiltros.direccion === 'ASC' ? 'DESC' : 'ASC';
            } else {
                EstadoFiltros.ordenarPor = campo;
                EstadoFiltros.direccion = 'ASC';
            }
            cargarTabla();
        });
    });
}

function mostrarToast(mensaje, esError = false) {
    const toastEl = document.getElementById('toastGeneral');
    document.getElementById('toastMensaje').textContent = mensaje;
    toastEl.classList.toggle('bg-success', !esError);
    toastEl.classList.toggle('bg-danger', esError);
    new bootstrap.Toast(toastEl).show();
}
