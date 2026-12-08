/**
 * Lógica específica de la vista de Gestión de Camiones y Logística.
 * Responsabilidades:
 *  1. Selección masiva de solicitudes de rutas (checkbox 'seleccionar-todas').
 *  2. Filtrado dinámico en tiempo real de la tabla de flota de camiones (por patente, chofer y estado).
 *  3. Filas expandibles (acordeón) en la tabla de rutas para visualizar las entregas asignadas.
 */

(function () {
  'use strict';

  function inicializarGestionCamiones() {
    // =========================================================================
    // FILAS EXPANDIBLES DE ENTREGAS EN TABLA DE RUTAS (delegado para HTMX)
    // =========================================================================
    document.addEventListener('click', function (event) {
      const toggleBtn = event.target.closest('[data-ruta-toggle]');
      if (!toggleBtn) return;

      const detailId = toggleBtn.getAttribute('aria-controls');
      if (!detailId) return;

      const detailRow = document.getElementById(detailId);
      if (!detailRow) return;

      const rutaId = toggleBtn.getAttribute('data-ruta-id') || '';
      const willExpand = toggleBtn.getAttribute('aria-expanded') !== 'true';

      toggleBtn.setAttribute('aria-expanded', willExpand ? 'true' : 'false');
      toggleBtn.setAttribute(
        'aria-label',
        willExpand
          ? `Contraer entregas de la ruta ${rutaId}`.trim()
          : `Expandir entregas de la ruta ${rutaId}`.trim()
      );
      toggleBtn.setAttribute(
        'title',
        willExpand ? 'Ocultar entregas asignadas' : 'Ver entregas asignadas'
      );

      detailRow.hidden = !willExpand;

      const summaryRow = toggleBtn.closest('tr.ruta-row');
      if (summaryRow) {
        summaryRow.classList.toggle('is-expanded', willExpand);
      }
    });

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
