/**
 * Modulo de acceso al API REST del backend Spring Boot.
 * Todo el consumo se realiza mediante Fetch API (sin jQuery).
 */
const API_BASE = '/api/aplicaciones';

/**
 * Construye un query string a partir del objeto de filtros actuales,
 * omitiendo los valores vacios/nulos.
 */
function construirQueryString(params) {
    const query = new URLSearchParams();
    Object.entries(params).forEach(([clave, valor]) => {
        if (valor !== null && valor !== undefined && valor !== '') {
            query.append(clave, valor);
        }
    });
    return query.toString();
}

const ApiService = {

    async obtenerAplicaciones(filtros) {
        const qs = construirQueryString(filtros);
        const respuesta = await fetch(`${API_BASE}?${qs}`);
        if (!respuesta.ok) throw new Error('Error al obtener aplicaciones');
        return respuesta.json();
    },

    async obtenerPorId(id) {
        const respuesta = await fetch(`${API_BASE}/${id}`);
        if (!respuesta.ok) throw new Error('Error al obtener el detalle');
        return respuesta.json();
    },

    async obtenerEstadisticas(filtros) {
        const qs = construirQueryString(filtros);
        const respuesta = await fetch(`${API_BASE}/estadisticas?${qs}`);
        if (!respuesta.ok) throw new Error('Error al obtener estadisticas');
        return respuesta.json();
    },

    async obtenerGrafico(endpoint, filtros) {
        const qs = construirQueryString(filtros);
        const respuesta = await fetch(`${API_BASE}/graficos/${endpoint}?${qs}`);
        if (!respuesta.ok) throw new Error(`Error al obtener grafico ${endpoint}`);
        return respuesta.json();
    },

    async obtenerCatalogo(nombre) {
        const respuesta = await fetch(`${API_BASE}/catalogos/${nombre}`);
        if (!respuesta.ok) throw new Error(`Error al obtener catalogo ${nombre}`);
        return respuesta.json();
    }
};
