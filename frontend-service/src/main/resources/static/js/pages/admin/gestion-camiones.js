/**
 * Lógica específica de la vista de Gestión de Camiones y Logística.
 * Responsabilidades:
 *  1. Selección masiva de solicitudes de rutas (checkbox 'seleccionar-todas').
 *  2. Filtrado dinámico en tiempo real de la tabla de flota de camiones (por patente, chofer y estado).
 */

(function () {
  'use strict';

  function inicializarGestionCamiones() {
    // =========================================================================
    // SELECCIÓN DE SOLICITUDES DE RUTA (delegado para sobrevivir swaps HTMX)
    // =========================================================================
    document.addEventListener('change', function (event) {
      const target = event.target;
      if (!target) return;

      if (target.id === 'seleccionar-todas') {
        const checkboxesSolicitud = document.querySelectorAll('input[name="solicitud"]');
        checkboxesSolicitud.forEach(cb => {
          cb.checked = target.checked;
        });
        return;
      }

      if (target.matches('input[name="solicitud"]')) {
        const selectAllCheckbox = document.getElementById('seleccionar-todas');
        if (!selectAllCheckbox) return;
        const checkboxesSolicitud = document.querySelectorAll('input[name="solicitud"]');
        const todosMarcados = checkboxesSolicitud.length > 0 && Array.from(checkboxesSolicitud).every(c => c.checked);
        const algunoMarcado = Array.from(checkboxesSolicitud).some(c => c.checked);
        selectAllCheckbox.checked = todosMarcados;
        selectAllCheckbox.indeterminate = !todosMarcados && algunoMarcado;
      }
    });

    // =========================================================================
    // FILTRADO DE LA TABLA DE CAMIONES
    // =========================================================================
    const inputBuscar = document.getElementById('buscar-patente');
    const selectEstado = document.getElementById('filter-estado');

    function filtrarTabla() {
      const filasTabla = document.querySelectorAll('#tabla-camiones-data tbody tr');
      if (!filasTabla.length) return;
      const texto = (inputBuscar ? inputBuscar.value : '').trim().toLowerCase();
      const estado = selectEstado ? selectEstado.value : 'todos';

      filasTabla.forEach(fila => {
        const patente = (fila.getAttribute('data-patente') || '').toLowerCase();
        const chofer = (fila.getAttribute('data-chofer') || '').toLowerCase();
        const filaEstado = fila.getAttribute('data-estado');

        // Ignorar filas sin atributos de datos de camión (ej. mensaje de tabla vacía)
        if (!patente && !chofer && !filaEstado) return;

        const coincideTexto = !texto || patente.includes(texto) || chofer.includes(texto);
        const coincideEstado = (estado === 'todos') || (estado === filaEstado);

        if (coincideTexto && coincideEstado) {
          fila.style.display = '';
        } else {
          fila.style.display = 'none';
        }
      });
    }

    if (inputBuscar) {
      inputBuscar.addEventListener('input', filtrarTabla);
      inputBuscar.addEventListener('search', filtrarTabla);
    }

    if (selectEstado) {
      selectEstado.addEventListener('change', filtrarTabla);
    }

    document.addEventListener('htmx:afterSwap', filtrarTabla);
  }

  // Inicialización segura según estado del DOM
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', inicializarGestionCamiones);
  } else {
    inicializarGestionCamiones();
  }
})();
