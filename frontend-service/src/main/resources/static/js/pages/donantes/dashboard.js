const categoriaSelect = document.getElementById('filter-categoria');
  const subcategoriaSelect = document.getElementById('filter-subcategoria');
  const subcategoriasFeedback = document.getElementById('subcategorias-feedback');
  let solicitudSubcategorias = 0;

  categoriaSelect?.addEventListener('change', async () => {
    const categoriaId = categoriaSelect.value;
    const solicitudActual = ++solicitudSubcategorias;
    subcategoriaSelect.replaceChildren(new Option(
            categoriaId ? 'Cargando subcategorías…' : 'Todas', ''
    ));
    subcategoriaSelect.disabled = true;
    subcategoriasFeedback.textContent = categoriaId ? 'Cargando subcategorías.' : '';
    if (!categoriaId) return;

    try {
      const respuesta = await fetch(
              `/donantes/subcategorias?categoriaId=${encodeURIComponent(categoriaId)}`,
              { headers: { 'Accept': 'application/json' } }
      );
      if (!respuesta.ok) {
        if (solicitudActual === solicitudSubcategorias) {
          subcategoriaSelect.replaceChildren(new Option('No se pudieron cargar', ''));
          subcategoriasFeedback.textContent = 'No se pudieron cargar las subcategorías.';
        }
        return;
      }
      const subcategorias = await respuesta.json();
      if (solicitudActual !== solicitudSubcategorias) return;

      subcategoriaSelect.replaceChildren(new Option('Todas', ''));
      subcategorias.forEach(subcategoria => {
        subcategoriaSelect.add(new Option(subcategoria.nombre, subcategoria.id));
      });
      subcategoriaSelect.disabled = false;
      subcategoriasFeedback.textContent = `${subcategorias.length} subcategorías disponibles.`;
    } catch (error) {
      if (solicitudActual !== solicitudSubcategorias) return;
      subcategoriaSelect.replaceChildren(new Option('No se pudieron cargar', ''));
      subcategoriasFeedback.textContent = 'No se pudieron cargar las subcategorías.';
    }
  });

  // =========================================================================
  // FEEDBACK DE CARGA PROGRESIVA Y RESILIENCIA EN KPIs ASÍNCRONOS (HTMX)
  // =========================================================================
  const SLOW_LOAD_THRESHOLD_MS = 3000;
  const kpiTimers = new Map();

  function obtenerTarjetasRelacionadas(targetEl) {
    if (!targetEl) return [];
    if (targetEl.id === 'kpi-impacto-total') {
      const entidadesCard = document.getElementById('kpi-entidades-asistidas');
      return entidadesCard ? [targetEl, entidadesCard] : [targetEl];
    }
    if (targetEl.id === 'kpi-mision-actual') {
      return [targetEl];
    }
    return [];
  }

  function limpiarTimerKpi(cardId) {
    const timerId = kpiTimers.get(cardId);
    if (timerId !== undefined) {
      clearTimeout(timerId);
      kpiTimers.delete(cardId);
    }
  }

  function marcarEstadoReintento(cards) {
    cards.forEach(card => {
      card.setAttribute('aria-busy', 'true');
      const retryBtn = card.querySelector('.impact-kpi-card__retry');
      if (retryBtn) {
        retryBtn.disabled = true;
        const label = retryBtn.querySelector('span');
        if (label) label.textContent = 'Cargando…';
      }
      const errorEl = card.querySelector('.impact-kpi-card__error');
      if (errorEl) {
        errorEl.textContent = 'Cargando métricas… Esperá un momento.';
      }
    });
  }

  function renderizarErrorDeRedEnCard(card, retryUrl, retryTarget, mensaje) {
    card.setAttribute('aria-busy', 'false');
    card.classList.remove('impact-kpi-card--loading');

    const heading = card.querySelector('h3');
    const watermark = card.querySelector('svg.impact-kpi-card__watermark, svg.mission-kpi-watermark');
    const fragmento = document.createDocumentFragment();

    if (heading) fragmento.appendChild(heading.cloneNode(true));

    if (card.id !== 'kpi-mision-actual') {
      const metricDiv = document.createElement('div');
      metricDiv.className = 'impact-kpi-card__metric';
      const valSpan = document.createElement('span');
      valSpan.className = 'impact-kpi-card__value impact-kpi-card__value--unavailable';
      valSpan.setAttribute('aria-label', 'Dato no disponible');
      valSpan.textContent = '—';
      metricDiv.appendChild(valSpan);
      fragmento.appendChild(metricDiv);
    }

    const errP = document.createElement('p');
    errP.className = 'impact-kpi-card__error';
    errP.setAttribute('role', 'alert');
    errP.textContent = mensaje;
    fragmento.appendChild(errP);

    const retryBtn = document.createElement('button');
    retryBtn.type = 'button';
    retryBtn.className = 'impact-kpi-card__retry';
    retryBtn.setAttribute('data-hx-get', retryUrl);
    retryBtn.setAttribute('data-hx-target', retryTarget);
    retryBtn.setAttribute('data-hx-swap', 'outerHTML');
    retryBtn.setAttribute('data-hx-request', '{"timeout":12000}');
    retryBtn.setAttribute('data-hx-disabled-elt', 'this');
    retryBtn.innerHTML =
      '<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true" focusable="false">' +
      '<polyline points="23 4 23 10 17 10"></polyline>' +
      '<path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"></path>' +
      '</svg><span>Reintentar</span>';
    fragmento.appendChild(retryBtn);

    if (watermark) fragmento.appendChild(watermark.cloneNode(true));

    card.replaceChildren(fragmento);
    if (window.htmx) {
      window.htmx.process(card);
    }
  }

  function programarAvisoCargaLenta(cardId, cards) {
    limpiarTimerKpi(cardId);
    const timerId = setTimeout(() => {
      cards.forEach(card => {
        if (!document.body.contains(card) || card.getAttribute('aria-busy') !== 'true') return;
        const statusText = card.querySelector('[data-kpi-loading-text], .impact-kpi-card__error');
        if (statusText) {
          statusText.textContent = 'Esto está tardando un poco más de lo habitual. Esperá un momento…';
        }
      });
    }, SLOW_LOAD_THRESHOLD_MS);
    kpiTimers.set(cardId, timerId);
  }

  // Cubre la carga inicial si HTMX disparó hx-trigger="load" antes de ejecutarse este módulo
  ['kpi-impacto-total', 'kpi-mision-actual'].forEach(cardId => {
    const el = document.getElementById(cardId);
    if (el && el.getAttribute('aria-busy') === 'true') {
      programarAvisoCargaLenta(cardId, obtenerTarjetasRelacionadas(el));
    }
  });

  document.body.addEventListener('htmx:beforeRequest', event => {
    const target = event.detail?.target;
    const cards = obtenerTarjetasRelacionadas(target);
    if (cards.length === 0) return;

    const esReintento = !target.classList.contains('impact-kpi-card--loading');
    if (esReintento) {
      marcarEstadoReintento(cards);
    }

    programarAvisoCargaLenta(target.id, cards);
  });

  document.body.addEventListener('htmx:afterRequest', event => {
    const target = event.detail?.target;
    if (!target || !target.id) return;
    limpiarTimerKpi(target.id);
  });

  function manejarErrorHtmxKpi(event, mensajePorDefecto) {
    const target = event.detail?.target;
    const cards = obtenerTarjetasRelacionadas(target);
    if (cards.length === 0) return;

    limpiarTimerKpi(target.id);
    const esMision = target.id === 'kpi-mision-actual';
    const retryUrl = esMision
      ? '/donantes/dashboard/fragmento-mision-actual'
      : '/donantes/dashboard/fragmento-metricas-impacto';
    const retryTarget = esMision ? '#kpi-mision-actual' : '#kpi-impacto-total';

    cards.forEach(card => renderizarErrorDeRedEnCard(card, retryUrl, retryTarget, mensajePorDefecto));
  }

  document.body.addEventListener('htmx:timeout', event => {
    manejarErrorHtmxKpi(event, 'La carga tardó demasiado. Probá de nuevo.');
  });

  document.body.addEventListener('htmx:sendError', event => {
    manejarErrorHtmxKpi(event, 'No pudimos conectarnos para cargar este dato. Probá de nuevo.');
  });

  document.body.addEventListener('htmx:responseError', event => {
    manejarErrorHtmxKpi(event, 'No pudimos cargar este dato en este momento. Probá de nuevo.');
  });
