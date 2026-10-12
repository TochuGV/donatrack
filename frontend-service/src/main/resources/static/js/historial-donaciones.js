document.addEventListener('DOMContentLoaded', () => {

  // -------------------------------------------------------------
  // Manejo del ModalEditar
  // -------------------------------------------------------------
  const modalEditar = document.getElementById('modal-editar-donacion');
  const inputDonacionId = document.getElementById('input-donacion-id');
  const inputReturnUrl = document.getElementById('input-return-url');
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
    if (inputReturnUrl) {
      inputReturnUrl.value = window.location.pathname + window.location.search;
    }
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

  // Guardamos las subcategorías iniciales del DOM
  const todasLasSubcategorias = Array.from(selectSubcategoria ? selectSubcategoria.options : [])
    .map(opt => ({
      value: opt.value,
      text: opt.textContent,
      categoriaId: opt.getAttribute('data-categoria-id') || ''
    }))
    .filter(item => item.value !== '');

  function sincronizarSubcategorias(subIdASeleccionar = null) {
    if (!selectCategoria || !selectSubcategoria) return;
    const selectedCatId = selectCategoria.value;

    selectSubcategoria.innerHTML = '';

    if (!selectedCatId) {
      selectSubcategoria.disabled = true;
      const optDefault = document.createElement('option');
      optDefault.value = '';
      optDefault.textContent = 'Elija categoría';
      selectSubcategoria.appendChild(optDefault);
      return;
    }

    selectSubcategoria.disabled = false;
    const optTodas = document.createElement('option');
    optTodas.value = '';
    optTodas.textContent = 'Todas';
    selectSubcategoria.appendChild(optTodas);

    const filtradas = todasLasSubcategorias.filter(sub => !sub.categoriaId || sub.categoriaId === selectedCatId);
    filtradas.forEach(sub => {
      const opt = document.createElement('option');
      opt.value = sub.value;
      opt.textContent = sub.text;
      opt.setAttribute('data-categoria-id', sub.categoriaId);
      if (subIdASeleccionar !== null && String(sub.value) === String(subIdASeleccionar)) {
        opt.selected = true;
      }
      selectSubcategoria.appendChild(opt);
    });

    if (subIdASeleccionar === null) {
      selectSubcategoria.value = '';
    }
  }

  if (selectCategoria && selectSubcategoria) {
    const subActualVal = selectSubcategoria.value;
    sincronizarSubcategorias(subActualVal || null);
    selectCategoria.addEventListener('change', () => sincronizarSubcategorias(null));
  }

  // -------------------------------------------------------------
  // Carga asíncrona de métricas
  // -------------------------------------------------------------
  async function cargarMetricas(urlOverride = null) {
    let desdeVal = null;
    let hastaVal = null;

    if (urlOverride) {
      try {
        const u = new URL(urlOverride, window.location.origin);
        desdeVal = u.searchParams.get('desde');
        hastaVal = u.searchParams.get('hasta');
      } catch (ignored) {}
    }

    if (!desdeVal) {
      const inputDesde = document.getElementById('filter-fecha-desde');
      if (inputDesde && inputDesde.value) desdeVal = inputDesde.value;
    }
    if (!hastaVal) {
      const inputHasta = document.getElementById('filter-fecha-hasta');
      if (inputHasta && inputHasta.value) hastaVal = inputHasta.value;
    }

    let url = '/admin/historial-donaciones/api/metricas?';
    if (desdeVal) url += 'desde=' + encodeURIComponent(desdeVal) + '&';
    if (hastaVal) url += 'hasta=' + encodeURIComponent(hastaVal);

    const periodoLabel = document.getElementById('periodo-label');
    if (periodoLabel) {
      periodoLabel.textContent = (desdeVal || hastaVal) ? 'Total del Período:' : 'Total (Últimos 30 días):';
    }

    function resetearKpis() {
      actualizarKpi('kpi-total', '-');
      actualizarKpi('kpi-entregadas', '-');
      actualizarKpi('kpi-deposito', '-');
      actualizarKpi('kpi-vencidas', '-');
      actualizarKpi('kpi-porcentaje', '-');
    }

    try {
      const response = await fetch(url);
      if (!response.ok) {
        console.error('Error fetching metrics. Status:', response.status);
        resetearKpis();
        return;
      }
      const metricas = await response.json();

      actualizarKpi('kpi-total', metricas.totalPeriodo);
      actualizarKpi('kpi-entregadas', metricas.entregadas);
      actualizarKpi('kpi-deposito', metricas.enDeposito);
      actualizarKpi('kpi-vencidas', metricas.vencidas);
      const porcentaje = metricas.porcentajeEntregadas ? (metricas.porcentajeEntregadas.endsWith('%') ? metricas.porcentajeEntregadas : metricas.porcentajeEntregadas + '%') : '0%';
      actualizarKpi('kpi-porcentaje', porcentaje);
    } catch (error) {
      console.error('Error fetching metrics:', error);
      resetearKpis();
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
  // Filtrado AJAX y control de historial popstate
  // -------------------------------------------------------------
  const formFiltros = document.getElementById('form-filtros-donaciones');
  let abortController = null;

  function rehidratarFormularioDesdeUrl(urlStr) {
    try {
      const u = new URL(urlStr, window.location.origin);
      const params = u.searchParams;

      const inputQ = document.getElementById('buscar-donacion');
      if (inputQ) inputQ.value = params.get('q') || '';

      const inputDesde = document.getElementById('filter-fecha-desde');
      if (inputDesde) inputDesde.value = params.get('desde') || '';

      const inputHasta = document.getElementById('filter-fecha-hasta');
      if (inputHasta) inputHasta.value = params.get('hasta') || '';

      const selectEstado = document.getElementById('filter-estado');
      if (selectEstado) selectEstado.value = params.get('estado') || '';

      const selectCat = document.getElementById('filter-categoria');
      if (selectCat) selectCat.value = params.get('idCategoria') || '';

      sincronizarSubcategorias(params.get('idSubcategoria'));
    } catch (e) {
      console.warn('Error al rehidratar formulario:', e);
    }
  }

  async function ejecutarFiltradoAjax(url, { push = true, actualizarMetricas = false } = {}) {
    if (abortController) {
      abortController.abort();
    }
    abortController = new AbortController();

    const tableContainer = document.getElementById('workspace-table-container');
    if (tableContainer) tableContainer.classList.add('is-loading');

    try {
      const resp = await fetch(url, {
        headers: {
          'X-Requested-With': 'XMLHttpRequest'
        },
        signal: abortController.signal
      });

      if (!resp.ok) {
        console.warn('Fallback a recarga tradicional tras error HTTP status:', resp.status);
        window.location.href = url;
        return;
      }

      const htmlFragment = await resp.text();
      const currentContainer = document.getElementById('workspace-table-container');
      if (currentContainer) {
        currentContainer.outerHTML = htmlFragment;
      }

      const nuevoContainer = document.getElementById('workspace-table-container');
      if (nuevoContainer) {
        nuevoContainer.classList.remove('is-loading');
      }

      if (push) {
        window.history.pushState(null, '', url);
      }
      vincularBotonesEdicion();
      if (actualizarMetricas) {
        cargarMetricas(url);
      }
    } catch (err) {
      if (err.name === 'AbortError') {
        return; // Petición cancelada intencionalmente por nueva acción
      }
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

      // Preservar tamaño de página seleccionado
      const selectTamano = document.getElementById('tamano-pagina');
      if (selectTamano && selectTamano.value) {
        params.set('size', selectTamano.value);
      }
      // Reiniciar a la primera página al aplicar nuevos filtros
      params.set('page', '0');

      const url = formFiltros.action + (params.toString() ? '?' + params.toString() : '');
      ejecutarFiltradoAjax(url, { push: true, actualizarMetricas: true });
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

        sincronizarSubcategorias(null);
        ejecutarFiltradoAjax(btnLimpiar.href, { push: true, actualizarMetricas: true });
      });
    }
  }

  // -------------------------------------------------------------
  // Delegación de eventos para Navegación Paginada AJAX
  // -------------------------------------------------------------
  document.addEventListener('click', (e) => {
    const enlacePaginacion = e.target.closest('#workspace-table-container .pagination-controls a');
    if (enlacePaginacion && enlacePaginacion.href) {
      e.preventDefault();
      ejecutarFiltradoAjax(enlacePaginacion.href, { push: true, actualizarMetricas: false });
    }
  });

  document.addEventListener('change', (e) => {
    if (e.target && e.target.id === 'tamano-pagina') {
      const nuevoTamano = e.target.value;
      const currentUrl = new URL(window.location.href);
      currentUrl.searchParams.set('size', nuevoTamano);
      currentUrl.searchParams.set('page', '0');
      ejecutarFiltradoAjax(currentUrl.toString(), { push: true, actualizarMetricas: false });
    }
  });

  window.addEventListener('popstate', () => {
    const prevDesde = document.getElementById('filter-fecha-desde') ? document.getElementById('filter-fecha-desde').value : '';
    const prevHasta = document.getElementById('filter-fecha-hasta') ? document.getElementById('filter-fecha-hasta').value : '';
    rehidratarFormularioDesdeUrl(window.location.href);
    const newDesde = document.getElementById('filter-fecha-desde') ? document.getElementById('filter-fecha-desde').value : '';
    const newHasta = document.getElementById('filter-fecha-hasta') ? document.getElementById('filter-fecha-hasta').value : '';
    const fechasCambiaron = prevDesde !== newDesde || prevHasta !== newHasta;
    ejecutarFiltradoAjax(window.location.href, { push: false, actualizarMetricas: fechasCambiaron });
  });

  // Carga inicial
  cargarMetricas();
});