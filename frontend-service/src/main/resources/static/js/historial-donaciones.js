document.addEventListener('DOMContentLoaded', () => {

  // -------------------------------------------------------------
  // Manejo del ModalEditar
  // -------------------------------------------------------------
  const modalEditar = document.getElementById('modal-editar-donacion');
  const inputDonacionId = document.getElementById('input-donacion-id');
  const modalCodigo = document.getElementById('modal-donacion-codigo');
  const modalSubtitulo = document.getElementById('modal-donacion-subtitulo');
  const selectEstado = document.getElementById('modal-select-estado');
  const textareaMotivo = document.getElementById('modal-input-motivo');

  function manejarAbrirEditar(e) {
    e.preventDefault();
    const btn = e.currentTarget;
    const id = btn.getAttribute('data-id');
    const codigo = btn.getAttribute('data-codigo');
    const descripcion = btn.getAttribute('data-descripcion') || '';
    const estadoActual = btn.getAttribute('data-estado') || '';

    if (inputDonacionId) inputDonacionId.value = id;
    if (modalCodigo) modalCodigo.textContent = codigo;
    if (modalSubtitulo) modalSubtitulo.textContent = descripcion;
    if (selectEstado) selectEstado.value = estadoActual;
    if (textareaMotivo) textareaMotivo.value = '';

    if (window.UICore && typeof window.UICore.abrirModal === 'function') {
      window.UICore.abrirModal(modalEditar, btn);
    } else if (modalEditar) {
      modalEditar.classList.remove('is-closed');
      modalEditar.classList.add('is-active');
    }
  }

  function vincularBotonesEdicion() {
    document.querySelectorAll('.btn-abrir-editar').forEach(btn => {
      btn.removeEventListener('click', manejarAbrirEditar);
      btn.addEventListener('click', manejarAbrirEditar);
    });
  }

  if (modalEditar) {
    vincularBotonesEdicion();

    modalEditar.querySelectorAll('[data-action="cerrar-modal"]').forEach(btn => {
      btn.addEventListener('click', (e) => {
        e.preventDefault();
        if (window.UICore && typeof window.UICore.cerrarModal === 'function') {
          window.UICore.cerrarModal(modalEditar);
        } else {
          modalEditar.classList.remove('is-active');
          modalEditar.classList.add('is-closed');
        }
      });
    });
  }

  // -------------------------------------------------------------
  // Filtrado de Subcategorías
  // -------------------------------------------------------------
  const selectCategoria = document.getElementById('filter-categoria');
  const selectSubcategoria = document.getElementById('filter-subcategoria');
  
  function sincronizarSubcategorias() {
    if (!selectCategoria || !selectSubcategoria) return;
    const selectedCatId = selectCategoria.value;
    const subOptions = Array.from(selectSubcategoria.options);

    if (!selectedCatId) {
      selectSubcategoria.disabled = true;
      selectSubcategoria.value = '';
      if (subOptions.length > 0) {
        subOptions[0].textContent = 'Elija categoría';
      }
      subOptions.forEach((opt, idx) => {
        if (idx > 0) opt.hidden = true;
      });
    } else {
      selectSubcategoria.disabled = false;
      if (subOptions.length > 0) {
        subOptions[0].textContent = 'Todas';
      }
      subOptions.forEach((opt, idx) => {
        if (idx === 0) {
          opt.hidden = false;
          return;
        }
        const optCatId = opt.getAttribute('data-categoria-id');
        opt.hidden = (optCatId !== selectedCatId);
      });

      const optActual = selectSubcategoria.selectedOptions[0];
      if (optActual && optActual.hidden) {
        selectSubcategoria.value = '';
      }
    }
  }

  if (selectCategoria && selectSubcategoria) {
    sincronizarSubcategorias();
    selectCategoria.addEventListener('change', sincronizarSubcategorias);
  }

  // -------------------------------------------------------------
  // Carga asíncrona de métricas
  // -------------------------------------------------------------
  async function cargarMetricas() {
    const inputDesde = document.getElementById('filter-fecha-desde');
    const inputHasta = document.getElementById('filter-fecha-hasta');

    let url = '/admin/historial-donaciones/api/metricas?';
    if (inputDesde && inputDesde.value) url += 'desde=' + encodeURIComponent(inputDesde.value) + '&';
    if (inputHasta && inputHasta.value) url += 'hasta=' + encodeURIComponent(inputHasta.value);

    try {
      const response = await fetch(url);
      if (!response.ok) throw new Error('Network response was not ok');
      const metricas = await response.json();

      actualizarKpi('kpi-total', metricas.totalPeriodo);
      actualizarKpi('kpi-entregadas', metricas.entregadas);
      actualizarKpi('kpi-deposito', metricas.enDeposito);
      actualizarKpi('kpi-vencidas', metricas.vencidas);
      const porcentaje = metricas.porcentajeEntregadas ? (metricas.porcentajeEntregadas.endsWith('%') ? metricas.porcentajeEntregadas : metricas.porcentajeEntregadas + '%') : '0%';
      actualizarKpi('kpi-porcentaje', porcentaje);
    } catch (error) {
      console.error('Error fetching metrics:', error);
      actualizarKpi('kpi-total', '-');
      actualizarKpi('kpi-entregadas', '-');
      actualizarKpi('kpi-deposito', '-');
      actualizarKpi('kpi-vencidas', '-');
      actualizarKpi('kpi-porcentaje', '-');
    }
  }

  function actualizarKpi(id, valor) {
    const el = document.getElementById(id);
    if (el) {
      el.textContent = valor;
      el.classList.remove('skeleton-text');
    }
  }

  // -------------------------------------------------------------
  // Mejora Progresiva: Filtrado AJAX sin recargar página completa
  // -------------------------------------------------------------
  const formFiltros = document.getElementById('form-filtros-donaciones');

  async function ejecutarFiltradoAjax(url) {
    const tableContainer = document.getElementById('workspace-table-container');
    if (tableContainer) tableContainer.classList.add('is-loading');

    try {
      const resp = await fetch(url, {
        headers: {
          'X-Requested-With': 'XMLHttpRequest'
        }
      });

      if (!resp.ok) throw new Error('Error al filtrar: ' + resp.status);

      const htmlFragment = await resp.text();
      const currentContainer = document.getElementById('workspace-table-container');
      if (currentContainer) {
        currentContainer.outerHTML = htmlFragment;
      }

      const nuevoContainer = document.getElementById('workspace-table-container');
      if (nuevoContainer) {
        nuevoContainer.classList.remove('is-loading');
      }

      window.history.pushState(null, '', url);
      vincularBotonesEdicion();
      cargarMetricas();
    } catch (err) {
      console.warn('Fallback a recarga tradicional tras error AJAX:', err);
      window.location.href = url;
    } finally {
      const cont = document.getElementById('workspace-table-container');
      if (cont) cont.classList.remove('is-loading');
    }
  }

  if (formFiltros) {
    formFiltros.addEventListener('submit', (e) => {
      e.preventDefault();
      const formData = new FormData(formFiltros);
      const params = new URLSearchParams();
      for (const [key, val] of formData.entries()) {
        if (val !== null && val.trim() !== '') {
          params.append(key, val.trim());
        }
      }
      const url = formFiltros.action + (params.toString() ? '?' + params.toString() : '');
      ejecutarFiltradoAjax(url);
    });

    const btnLimpiar = document.getElementById('btn-limpiar-filtros');
    if (btnLimpiar) {
      btnLimpiar.addEventListener('click', (e) => {
        e.preventDefault();
        formFiltros.reset();

        const hoy = new Date();
        const hace30Dias = new Date();
        hace30Dias.setDate(hoy.getDate() - 30);
        const formatDate = d => {
          const anio = d.getFullYear();
          const mes = String(d.getMonth() + 1).padStart(2, '0');
          const dia = String(d.getDate()).padStart(2, '0');
          return `${anio}-${mes}-${dia}`;
        };

        const inputDesde = document.getElementById('filter-fecha-desde');
        const inputHasta = document.getElementById('filter-fecha-hasta');
        if (inputDesde) inputDesde.value = formatDate(hace30Dias);
        if (inputHasta) inputHasta.value = formatDate(hoy);

        sincronizarSubcategorias();
        ejecutarFiltradoAjax(btnLimpiar.href);
      });
    }
  }

  window.addEventListener('popstate', () => {
    ejecutarFiltradoAjax(window.location.href);
  });

  // Carga inicial
  cargarMetricas();
});