import { UICore } from '../../core/ui-core.js';

document.addEventListener('DOMContentLoaded', () => {

  // -------------------------------------------------------------
  // Elementos Principales del DOM
  // -------------------------------------------------------------
  const formFiltros = document.getElementById('form-filtros-donaciones');
  const inputEstado = document.getElementById('filter-estado');
  const inputSearch = document.getElementById('buscar-donacion');
  const btnClearSearch = document.getElementById('btn-limpiar-busqueda');
  const selectPreset = document.getElementById('select-preset-fechas');
  const containerFechasCustom = document.getElementById('container-fechas-personalizadas');
  const inputDesde = document.getElementById('filter-fecha-desde');
  const inputHasta = document.getElementById('filter-fecha-hasta');
  const btnAplicarFechas = document.getElementById('btn-aplicar-fechas');

  // Controles de Categorías (Opción 1B: Drawer Inline)
  const btnToggleDrawerCat = document.getElementById('btn-toggle-drawer-cat');
  const drawerCat = document.getElementById('drawer-filtros-categorias');
  const btnAplicarDrawerCat = document.getElementById('btn-aplicar-drawer-cat');
  const btnLimpiarDrawerCat = document.getElementById('btn-limpiar-drawer-cat');
  const badgeCountFiltros = document.getElementById('badge-count-filtros');
  const selectCategoria = document.getElementById('filter-categoria');
  const selectSubcategoria = document.getElementById('filter-subcategoria');

  const activeFiltersBar = document.getElementById('active-filters-bar');
  const statusPills = document.querySelectorAll('.status-pill');
  const selectEstadoMobile = document.getElementById('select-estado-mobile');
  const statusMobileDot = document.getElementById('status-mobile-dot');

  let abortController = null;
  let searchDebounceTimer = null;

  // -------------------------------------------------------------
  // Manejo del Modal de Edición de Estado
  // -------------------------------------------------------------
  const modalEditar = document.getElementById('modal-editar-donacion');
  const inputDonacionId = document.getElementById('input-donacion-id');
  const inputReturnUrl = document.getElementById('input-return-url');
  const modalCodigo = document.getElementById('modal-donacion-codigo');
  const modalSubtitulo = document.getElementById('modal-donacion-subtitulo');
  const selectModalEstado = document.getElementById('modal-select-estado');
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
    if (selectModalEstado) selectModalEstado.value = estadoActual;
    if (textareaMotivo) textareaMotivo.value = '';

    if (typeof UICore.abrirModal === "function") {
      UICore.abrirModal(modalEditar, btn);
    } else if (modalEditar) {
      if (typeof modalEditar.showModal === 'function') {
        modalEditar.showModal();
      } else {
        modalEditar.classList.add('is-active');
      }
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
    modalEditar.querySelectorAll('[data-action="cerrar-modal"], [data-dialog-close]').forEach(btn => {
      btn.addEventListener('click', (e) => {
        e.preventDefault();
        if (typeof UICore.cerrarModal === "function") {
          UICore.cerrarModal(modalEditar);
        } else if (typeof modalEditar.close === 'function') {
          modalEditar.close();
        } else {
          modalEditar.classList.remove('is-active');
        }
      });
    });
  }

  // -------------------------------------------------------------
  // Filtrado Jerárquico de Categorías y Subcategorías
  // -------------------------------------------------------------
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
      actualizarBadgeFiltros();
      return;
    }

    selectSubcategoria.disabled = false;
    const optTodas = document.createElement('option');
    optTodas.value = '';
    optTodas.textContent = 'Todas las subcategorías';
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
    actualizarBadgeFiltros();
  }

  function actualizarBadgeFiltros() {
    if (!badgeCountFiltros) return;
    let count = 0;
    if (selectCategoria && selectCategoria.value) count++;
    if (selectSubcategoria && selectSubcategoria.value) count++;

    badgeCountFiltros.textContent = count;
    if (count > 0) {
      badgeCountFiltros.classList.remove('is-hidden');
    } else {
      badgeCountFiltros.classList.add('is-hidden');
    }
  }

  if (selectCategoria && selectSubcategoria) {
    sincronizarSubcategorias(selectSubcategoria.value || null);
    selectCategoria.addEventListener('change', () => sincronizarSubcategorias(null));
    selectSubcategoria.addEventListener('change', actualizarBadgeFiltros);
  }

  // -------------------------------------------------------------
  // Manejo del Drawer Inline de Categorías (Opción 1B)
  // -------------------------------------------------------------
  function alternarDrawerCategorias(forzarEstado = null) {
    if (!drawerCat || !btnToggleDrawerCat) return;

    const debeAbrir = forzarEstado !== null
      ? forzarEstado
      : drawerCat.classList.contains('is-hidden');

    if (debeAbrir) {
      drawerCat.classList.remove('is-hidden');
      btnToggleDrawerCat.setAttribute('aria-expanded', 'true');
      if (selectCategoria) selectCategoria.focus();
    } else {
      drawerCat.classList.add('is-hidden');
      btnToggleDrawerCat.setAttribute('aria-expanded', 'false');
      btnToggleDrawerCat.focus();
    }
  }

  if (btnToggleDrawerCat && drawerCat) {
    btnToggleDrawerCat.addEventListener('click', (e) => {
      e.preventDefault();
      alternarDrawerCategorias();
    });

    if (btnAplicarDrawerCat) {
      btnAplicarDrawerCat.addEventListener('click', (e) => {
        e.preventDefault();
        dispararFiltradoFormulario();
      });
    }

    if (btnLimpiarDrawerCat) {
      btnLimpiarDrawerCat.addEventListener('click', (e) => {
        e.preventDefault();
        if (selectCategoria) selectCategoria.value = '';
        sincronizarSubcategorias(null);
        actualizarBadgeFiltros();
        dispararFiltradoFormulario();
      });
    }
  }

  // -------------------------------------------------------------
  // Botonera de Estados Simétrica (Pastillas Desktop + Select Mobile)
  // -------------------------------------------------------------
  const statusColors = {
    'EN_DEPOSITO': 'status-mobile-dot--info',
    'ASIGNACION_REALIZADA': 'status-mobile-dot--info',
    'LISTA_PARA_ENTREGAR': 'status-mobile-dot--success',
    'ENTREGADA': 'status-mobile-dot--success',
    'EN_TRASLADO': 'status-mobile-dot--warning',
    'ENTREGA_FALLIDA': 'status-mobile-dot--danger',
    'VENCIDA': 'status-mobile-dot--danger'
  };

  function actualizarDotMobile(estado) {
    if (!statusMobileDot) return;
    statusMobileDot.className = 'status-mobile-dot';
    if (estado && statusColors[estado]) {
      statusMobileDot.classList.add(statusColors[estado]);
    }
  }

  function actualizarVisualPillsEstado(estadoSeleccionado) {
    statusPills.forEach(pill => {
      const estadoPill = pill.getAttribute('data-estado');
      const esActivo = (!estadoSeleccionado && !estadoPill) || (estadoSeleccionado === estadoPill);
      pill.classList.toggle('is-active', esActivo);
      pill.setAttribute('aria-pressed', esActivo ? 'true' : 'false');
    });

    if (selectEstadoMobile) {
      selectEstadoMobile.value = estadoSeleccionado || '';
    }
    actualizarDotMobile(estadoSeleccionado);
  }

  statusPills.forEach(pill => {
    pill.addEventListener('click', () => {
      const nuevoEstado = pill.getAttribute('data-estado') || '';
      if (inputEstado) {
        inputEstado.value = nuevoEstado;
      }
      actualizarVisualPillsEstado(nuevoEstado);
      dispararFiltradoFormulario();
    });
  });

  if (selectEstadoMobile) {
    selectEstadoMobile.addEventListener('change', () => {
      const nuevoEstado = selectEstadoMobile.value;
      if (inputEstado) {
        inputEstado.value = nuevoEstado;
      }
      actualizarVisualPillsEstado(nuevoEstado);
      dispararFiltradoFormulario();
    });
  }

  // -------------------------------------------------------------
  // Manejo de Fechas con Presets Nativos
  // -------------------------------------------------------------
  function formatearFechaIso(fecha) {
    const anio = fecha.getFullYear();
    const mes = String(fecha.getMonth() + 1).padStart(2, '0');
    const dia = String(fecha.getDate()).padStart(2, '0');
    return `${anio}-${mes}-${dia}`;
  }

  function aplicarPresetFechas(presetKey) {
    if (presetKey === 'custom') {
      if (containerFechasCustom) containerFechasCustom.classList.remove('is-hidden');
      if (inputDesde && !inputDesde.value) {
        const hoy = new Date();
        const hace30 = new Date(hoy);
        hace30.setDate(hoy.getDate() - 30);
        inputDesde.value = formatearFechaIso(hace30);
        inputHasta.value = formatearFechaIso(hoy);
      }
      return;
    }

    if (inputDesde) inputDesde.value = '';
    if (inputHasta) inputHasta.value = '';
    if (containerFechasCustom) containerFechasCustom.classList.add('is-hidden');
  }

  if (selectPreset) {
    selectPreset.addEventListener('change', () => {
      const valor = selectPreset.value;
      if (valor === 'custom') {
        aplicarPresetFechas('custom');
        if (inputDesde) inputDesde.focus();
      } else {
        aplicarPresetFechas(valor);
        dispararFiltradoFormulario();
      }
    });
  }

  if (btnAplicarFechas) {
    btnAplicarFechas.addEventListener('click', (e) => {
      e.preventDefault();
      if (selectPreset) selectPreset.value = 'custom';
      dispararFiltradoFormulario();
    });
  }

  // -------------------------------------------------------------
  // Buscador Principal con Debounce y Botón de Limpieza
  // -------------------------------------------------------------
  if (inputSearch) {
    inputSearch.addEventListener('input', () => {
      const hayTexto = inputSearch.value.trim().length > 0;
      if (btnClearSearch) {
        btnClearSearch.classList.toggle('is-hidden', !hayTexto);
      }

      clearTimeout(searchDebounceTimer);
      searchDebounceTimer = setTimeout(() => {
        dispararFiltradoFormulario();
      }, 350);
    });

    if (btnClearSearch) {
      btnClearSearch.addEventListener('click', () => {
        inputSearch.value = '';
        btnClearSearch.classList.add('is-hidden');
        inputSearch.focus();
        dispararFiltradoFormulario();
      });
    }
  }

  // -------------------------------------------------------------
  // Renderizado de Chips de Filtros Activos con Descarte (✕)
  // -------------------------------------------------------------
  function renderActiveFilters() {
    if (!activeFiltersBar) return;
    activeFiltersBar.innerHTML = '';

    const filtrosActivos = [];

    // 1. Filtro de Texto
    const qVal = inputSearch ? inputSearch.value.trim() : '';
    if (qVal) {
      filtrosActivos.push({
        id: 'q',
        label: 'Búsqueda',
        valor: qVal,
        onRemove: () => {
          inputSearch.value = '';
          if (btnClearSearch) btnClearSearch.classList.add('is-hidden');
          dispararFiltradoFormulario();
        }
      });
    }

    // 2. Filtro de Estado
    const estadoVal = inputEstado ? inputEstado.value.trim() : '';
    if (estadoVal && estadoVal !== 'TODOS') {
      const matchingPill = Array.from(statusPills).find(p => p.getAttribute('data-estado') === estadoVal);
      const estadoLabel = matchingPill ? (matchingPill.querySelector('.status-pill__label')?.textContent || estadoVal) : estadoVal;
      filtrosActivos.push({
        id: 'estado',
        label: 'Estado',
        valor: estadoLabel,
        onRemove: () => {
          inputEstado.value = '';
          actualizarVisualPillsEstado('');
          dispararFiltradoFormulario();
        }
      });
    }

    // 3. Filtro de Categoría
    if (selectCategoria && selectCategoria.value) {
      const catText = selectCategoria.options[selectCategoria.selectedIndex]?.textContent || 'Categoría';
      filtrosActivos.push({
        id: 'categoria',
        label: 'Categoría',
        valor: catText,
        onRemove: () => {
          selectCategoria.value = '';
          sincronizarSubcategorias(null);
          actualizarBadgeFiltros();
          dispararFiltradoFormulario();
        }
      });
    }

    // 4. Filtro de Subcategoría
    if (selectSubcategoria && selectSubcategoria.value) {
      const subText = selectSubcategoria.options[selectSubcategoria.selectedIndex]?.textContent || 'Subcategoría';
      filtrosActivos.push({
        id: 'subcategoria',
        label: 'Subcategoría',
        valor: subText,
        onRemove: () => {
          selectSubcategoria.value = '';
          actualizarBadgeFiltros();
          dispararFiltradoFormulario();
        }
      });
    }

    // 5. Período Personalizado
    if (selectPreset && selectPreset.value === 'custom') {
      const desdeStr = inputDesde ? inputDesde.value : '';
      const hastaStr = inputHasta ? inputHasta.value : '';
      if (desdeStr || hastaStr) {
        filtrosActivos.push({
          id: 'fechas',
          label: 'Período',
          valor: `${desdeStr || '...'} a ${hastaStr || '...'}`,
          onRemove: () => {
            selectPreset.value = '30d';
            aplicarPresetFechas('30d');
            dispararFiltradoFormulario();
          }
        });
      }
    }

    if (filtrosActivos.length === 0) {
      return;
    }

    const labelHeader = document.createElement('span');
    labelHeader.className = 'active-filters-label';
    labelHeader.textContent = 'Filtros aplicados:';
    activeFiltersBar.appendChild(labelHeader);

    filtrosActivos.forEach(f => {
      const chip = document.createElement('span');
      chip.className = 'filter-chip';
      chip.innerHTML = `<strong>${f.label}:</strong> <span>${f.valor}</span>`;

      const btnRemove = document.createElement('button');
      btnRemove.type = 'button';
      btnRemove.className = 'filter-chip__remove';
      btnRemove.setAttribute('aria-label', `Quitar filtro ${f.label}`);
      btnRemove.innerHTML = `<svg viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>`;
      btnRemove.addEventListener('click', (e) => {
        e.preventDefault();
        f.onRemove();
      });

      chip.appendChild(btnRemove);
      activeFiltersBar.appendChild(chip);
    });

    const btnResetAll = document.createElement('button');
    btnResetAll.type = 'button';
    btnResetAll.className = 'btn-reset-filters';
    btnResetAll.textContent = 'Restablecer filtros';
    btnResetAll.addEventListener('click', (e) => {
      e.preventDefault();
      restablecerTodosLosFiltros();
    });
    activeFiltersBar.appendChild(btnResetAll);
  }

  function restablecerTodosLosFiltros() {
    if (inputSearch) inputSearch.value = '';
    if (btnClearSearch) btnClearSearch.classList.add('is-hidden');
    if (inputEstado) inputEstado.value = '';
    actualizarVisualPillsEstado('');
    if (selectCategoria) selectCategoria.value = '';
    sincronizarSubcategorias(null);
    actualizarBadgeFiltros();
    if (drawerCat) drawerCat.classList.add('is-hidden');
    if (btnToggleDrawerCat) btnToggleDrawerCat.setAttribute('aria-expanded', 'false');
    if (selectPreset) {
      selectPreset.value = '30d';
      aplicarPresetFechas('30d');
    }
    dispararFiltradoFormulario();
  }

  // -------------------------------------------------------------
  // Disparador del Formulario y Filtrado AJAX
  // -------------------------------------------------------------
  function dispararFiltradoFormulario() {
    if (!formFiltros) return;

    const formData = new FormData(formFiltros);
    const params = new URLSearchParams();

    for (const [key, val] of formData.entries()) {
      if (val !== null && val.trim() !== '') {
        params.append(key, val.trim());
      }
    }

    const selectTamano = document.getElementById('tamano-pagina-historial');
    if (selectTamano && selectTamano.value) {
      params.set('size', selectTamano.value);
    }
    params.set('page', '0');

    const url = formFiltros.action + (params.toString() ? '?' + params.toString() : '');
    ejecutarFiltradoAjax(url, { push: true, actualizarMetricas: true });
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
      actualizarBadgeFiltros();
      renderActiveFilters();

      if (actualizarMetricas) {
        cargarMetricas(url);
      }
    } catch (err) {
      if (err.name === 'AbortError') return;
      window.location.href = url;
    } finally {
      const cont = document.getElementById('workspace-table-container');
      if (cont) cont.classList.remove('is-loading');
    }
  }

  // -------------------------------------------------------------
  // Carga Asíncrona de Métricas desde el Endpoint Backend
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

    if (!desdeVal && inputDesde && inputDesde.value) desdeVal = inputDesde.value;
    if (!hastaVal && inputHasta && inputHasta.value) hastaVal = inputHasta.value;

    const presetVal = selectPreset ? selectPreset.value : '30d';
    let url = '/admin/historial-donaciones/api/metricas?';
    if (presetVal) url += 'preset=' + encodeURIComponent(presetVal) + '&';
    if (desdeVal) url += 'desde=' + encodeURIComponent(desdeVal) + '&';
    if (hastaVal) url += 'hasta=' + encodeURIComponent(hastaVal);

    try {
      const response = await fetch(url);
      if (!response.ok) return;
      const metricas = await response.json();

      actualizarKpi('kpi-deposito', metricas.enDeposito);
      actualizarKpi('kpi-vencidas', metricas.vencidas);
    } catch (error) {
      console.warn('Error al cargar métricas:', error);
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
  // Delegación de Eventos para Paginación AJAX
  // -------------------------------------------------------------
  document.addEventListener('click', (e) => {
    const enlacePaginacion = e.target.closest('#workspace-table-container .pagination-controls a');
    if (enlacePaginacion && enlacePaginacion.href) {
      e.preventDefault();
      ejecutarFiltradoAjax(enlacePaginacion.href, { push: true, actualizarMetricas: false });
    }
  });

  document.addEventListener('change', (e) => {
    if (e.target && e.target.id === 'tamano-pagina-historial') {
      const nuevoTamano = e.target.value;
      const currentUrl = new URL(window.location.href);
      currentUrl.searchParams.set('size', nuevoTamano);
      currentUrl.searchParams.set('page', '0');
      ejecutarFiltradoAjax(currentUrl.toString(), { push: true, actualizarMetricas: false });
    }
  });

  // -------------------------------------------------------------
  // Sincronización de Historial (Popstate / Botones Atrás/Adelante)
  // -------------------------------------------------------------
  function rehidratarFormularioDesdeUrl(urlStr) {
    try {
      const u = new URL(urlStr, window.location.origin);
      const params = u.searchParams;

      if (inputSearch) {
        inputSearch.value = params.get('q') || '';
        if (btnClearSearch) btnClearSearch.classList.toggle('is-hidden', !inputSearch.value);
      }

      const estadoParam = params.get('estado') || '';
      if (inputEstado) inputEstado.value = estadoParam;
      actualizarVisualPillsEstado(estadoParam);

      const presetParam = params.get('preset');
      const desdeParam = params.get('desde') || '';
      const hastaParam = params.get('hasta') || '';

      if (inputDesde) inputDesde.value = desdeParam;
      if (inputHasta) inputHasta.value = hastaParam;

      if (selectPreset) {
        if (presetParam === 'custom' || (!presetParam && (desdeParam || hastaParam))) {
          selectPreset.value = 'custom';
          if (containerFechasCustom) containerFechasCustom.classList.remove('is-hidden');
        } else if (presetParam) {
          selectPreset.value = presetParam;
          if (containerFechasCustom) containerFechasCustom.classList.add('is-hidden');
        } else {
          selectPreset.value = '30d';
          if (containerFechasCustom) containerFechasCustom.classList.add('is-hidden');
        }
      }

      if (selectCategoria) selectCategoria.value = params.get('idCategoria') || '';
      sincronizarSubcategorias(params.get('idSubcategoria'));
      actualizarBadgeFiltros();
      renderActiveFilters();
    } catch (e) {
      console.warn('Error al rehidratar formulario:', e);
    }
  }

  window.addEventListener('popstate', () => {
    rehidratarFormularioDesdeUrl(window.location.href);
    ejecutarFiltradoAjax(window.location.href, { push: false, actualizarMetricas: true });
  });

  // Inicialización en Carga
  actualizarVisualPillsEstado(inputEstado ? inputEstado.value : '');
  actualizarBadgeFiltros();
  renderActiveFilters();
  cargarMetricas();
});
