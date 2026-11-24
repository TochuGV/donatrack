/**
 * UI Core - Componentes y comportamientos globales
 * Agrupa la gestión agnóstica de:
 *  - Pestañas (Tabs).
 *  - Modales CSS y diálogos nativos.
 *  - Toasts y Notificaciones flotantes con desvanecimiento.
 *  - Tablas con desplazamiento responsivo y accesibilidad por teclado.
 *  - Buscadores con botón de limpieza.
 */

// =========================================================================
// TABS
// =========================================================================
function inicializarTabs() {
  const tablists = document.querySelectorAll('.tab-nav[role="tablist"]');
  if (!tablists.length) return;

  tablists.forEach(tabNav => {
    const tabBtns = Array.from(tabNav.querySelectorAll('.tab-nav-btn[role="tab"]'));
    const tabPanels = document.querySelectorAll('.tab-panel[role="tabpanel"]');

    function activarTab(targetTabId, darFoco = false) {
      let tabEncontrada = null;

      tabBtns.forEach(btn => {
        const esActivo = btn.id === targetTabId;
        if (esActivo) tabEncontrada = btn;
        btn.classList.toggle('is-active', esActivo);
        btn.setAttribute('aria-selected', esActivo ? 'true' : 'false');
        btn.setAttribute('tabindex', esActivo ? '0' : '-1');
        if (esActivo && darFoco) btn.focus();
      });

      tabPanels.forEach(panel => {
        const ariaLabelledby = panel.getAttribute('aria-labelledby');
        const panelActivo = ariaLabelledby === targetTabId;
        panel.classList.toggle('is-active', panelActivo);
        if (panelActivo) {
          panel.removeAttribute('hidden');
        } else {
          panel.setAttribute('hidden', '');
        }
      });

      return tabEncontrada;
    }

    tabBtns.forEach(btn => {
      btn.addEventListener('click', () => {
        activarTab(btn.id);
      });
    });

    // Navegación con teclado (Flechas Izquierda/Derecha, Arriba/Abajo, Inicio, Fin)
    tabNav.addEventListener('keydown', (e) => {
      const indexActual = tabBtns.indexOf(document.activeElement);
      if (indexActual === -1) return;

      let nuevoIndex = null;
      if (e.key === 'ArrowRight' || e.key === 'ArrowDown') {
        nuevoIndex = (indexActual + 1) % tabBtns.length;
      } else if (e.key === 'ArrowLeft' || e.key === 'ArrowUp') {
        nuevoIndex = (indexActual - 1 + tabBtns.length) % tabBtns.length;
      } else if (e.key === 'Home') {
        nuevoIndex = 0;
      } else if (e.key === 'End') {
        nuevoIndex = tabBtns.length - 1;
      }

      if (nuevoIndex !== null) {
        e.preventDefault();
        activarTab(tabBtns[nuevoIndex].id, true);
      }
    });

    // Sincronización con el hash presente en la URL
    function sincronizarConHash() {
      const hash = window.location.hash;
      if (!hash) return;
      const hashClean = hash.replace('#', '');

      // Caso 1: coincide con id de pestaña (ej. #tab-camiones o #tab-rutas)
      const tabPorId = tabBtns.find(b => b.id === hashClean);
      if (tabPorId) {
        activarTab(tabPorId.id);
        return;
      }

      // Caso 2: coincide con id de panel (ej. #panel-rutas o #rutas)
      const panelDirecto = Array.from(tabPanels).find(p => p.id === hashClean || p.id === `panel-${hashClean}`);
      if (panelDirecto) {
        const tabIdAsociado = panelDirecto.getAttribute('aria-labelledby');
        if (tabIdAsociado) activarTab(tabIdAsociado);
      }
    }

    sincronizarConHash();
    window.addEventListener('hashchange', sincronizarConHash);
  });
}

/**
 * Controlador reutilizable de tablist accesible (WAI-ARIA Tabs Pattern).
 * Gestiona role="tab", aria-selected, roving tabindex, navegación por teclado
 * (ArrowLeft/Right/Up/Down, Home, End) y anuncios opcionales en aria-live="polite".
 */
function vincularTablistAccesible(tablistEl, opciones = {}) {
  if (!tablistEl) return null;

  const {
    selectorTabs = '[role="tab"]',
    onChange = null,
    liveRegion = null,
    obtenerAnuncio = null
  } = opciones;

  function obtenerTabsDisponibles() {
    return Array.from(tablistEl.querySelectorAll(selectorTabs))
      .filter(tab => !tab.hidden && !tab.disabled);
  }

  function anunciar(mensaje) {
    if (!liveRegion || !mensaje) return;
    liveRegion.textContent = '';
    requestAnimationFrame(() => {
      liveRegion.textContent = mensaje;
    });
  }

  function activar(tabObjetivo, { enfocar = false, anunciarCambio = true, emitir = true } = {}) {
    const tabs = obtenerTabsDisponibles();
    if (!tabs.length) return null;

    const tabActiva = (tabObjetivo && tabs.includes(tabObjetivo)) ? tabObjetivo : tabs[0];

    tabs.forEach(tab => {
      const esActiva = tab === tabActiva;
      tab.classList.toggle('is-active', esActiva);
      tab.setAttribute('aria-selected', esActiva ? 'true' : 'false');
      tab.setAttribute('tabindex', esActiva ? '0' : '-1');
    });

    if (enfocar) {
      tabActiva.focus();
    }

    if (emitir && typeof onChange === 'function') {
      onChange(tabActiva);
    }

    if (anunciarCambio && typeof obtenerAnuncio === 'function') {
      anunciar(obtenerAnuncio(tabActiva));
    }

    return tabActiva;
  }

  function sincronizar() {
    const tabs = obtenerTabsDisponibles();
    if (!tabs.length) return null;
    const activaActual = tabs.find(t => t.getAttribute('aria-selected') === 'true' || t.classList.contains('is-active')) || tabs[0];
    return activar(activaActual, { enfocar: false, anunciarCambio: false, emitir: false });
  }

  tablistEl.addEventListener('click', (e) => {
    const tab = e.target.closest(selectorTabs);
    if (!tab || !tablistEl.contains(tab) || tab.hidden || tab.disabled) return;
    activar(tab, { enfocar: false, anunciarCambio: true, emitir: true });
  });

  tablistEl.addEventListener('keydown', (e) => {
    const tabs = obtenerTabsDisponibles();
    if (!tabs.length) return;

    const indexActual = tabs.indexOf(document.activeElement);
    if (indexActual === -1) return;

    let nuevoIndex = -1;
    if (e.key === 'ArrowRight' || e.key === 'ArrowDown') {
      nuevoIndex = (indexActual + 1) % tabs.length;
    } else if (e.key === 'ArrowLeft' || e.key === 'ArrowUp') {
      nuevoIndex = (indexActual - 1 + tabs.length) % tabs.length;
    } else if (e.key === 'Home') {
      nuevoIndex = 0;
    } else if (e.key === 'End') {
      nuevoIndex = tabs.length - 1;
    }

    if (nuevoIndex !== -1) {
      e.preventDefault();
      activar(tabs[nuevoIndex], { enfocar: true, anunciarCambio: true, emitir: true });
    }
  });

  sincronizar();

  return {
    activar,
    anunciar,
    obtenerTabs: obtenerTabsDisponibles,
    sincronizar
  };
}

// =========================================================================
// MODALS & NATIVE DIALOGS
// =========================================================================
let triggerModalActivo = null;

function abrirModal(modal, trigger = null) {
  if (!modal) return;
  if (trigger) {
    triggerModalActivo = trigger;
  }

  // Soporte para <dialog> nativo
  if (modal.tagName === 'DIALOG') {
    if (typeof modal.showModal === 'function') {
      if (!modal.open) modal.showModal();
    } else {
      modal.setAttribute('open', '');
    }
    // Foco inicial al primer control interactivo
    setTimeout(() => {
      const enfocable = modal.querySelector(
        '[autofocus], input:not([type="hidden"]):not([disabled]), select:not([disabled]), textarea:not([disabled]), button:not([disabled]):not([data-dialog-close]):not(.app-dialog__close-btn), a[href], [tabindex]:not([tabindex="-1"])'
      );
      if (enfocable) {
        enfocable.focus();
      }
    }, 50);
    return;
  }

  // Soporte para .modal (CSS tradicional)
  modal.classList.remove('is-closed');
  modal.classList.add('is-active');
  modal.dataset.openedAt = String(Date.now());

  // Focus al primer elemento interactivo
  setTimeout(() => {
    const primerEnfocable = modal.querySelector(
      '[autofocus], input:not([type="hidden"]):not([disabled]), select:not([disabled]), textarea:not([disabled]), button:not([disabled]):not(.modal-close), a[href], [tabindex]:not([tabindex="-1"])'
    );
    if (primerEnfocable) {
      primerEnfocable.focus();
    }
  }, 50);
}

function cerrarModal(modal) {
  if (!modal) return;

  if (modal.tagName === 'DIALOG') {
    if (typeof modal.close === 'function') {
      if (modal.open) modal.close();
    } else {
      modal.removeAttribute('open');
    }
    // Limpiar hash si la URL tiene el id del modal sin recargar ni alterar historial
    if (window.location.hash && window.location.hash === `#${modal.id}`) {
      history.replaceState(null, '', window.location.pathname + window.location.search);
    }
    if (triggerModalActivo) {
      triggerModalActivo.focus();
      triggerModalActivo = null;
    }
    return;
  }

  modal.classList.remove('is-active');
  modal.classList.add('is-closed');

  // Limpiar hash si la URL tiene el id del modal sin recargar ni alterar historial abruptamente
  if (window.location.hash && window.location.hash === `#${modal.id}`) {
    history.replaceState(null, '', window.location.pathname + window.location.search);
  }

  if (triggerModalActivo) {
    triggerModalActivo.focus();
    triggerModalActivo = null;
  }
}

function obtenerModalActivo() {
  // 1. Dialog nativo abierto
  const dialogActivo = document.querySelector('dialog[open], .app-dialog[open]');
  if (dialogActivo) return dialogActivo;

  // 2. Modal activo por clase
  const activoPorClase = document.querySelector('.modal.is-active:not(.is-closed)');
  if (activoPorClase) return activoPorClase;

  // 3. Modal por hash en URL si no fue cerrado
  if (window.location.hash) {
    try {
      const targetEl = document.querySelector(window.location.hash);
      if (targetEl && (targetEl.classList.contains('modal') || targetEl.tagName === 'DIALOG' || targetEl.classList.contains('app-dialog')) && !targetEl.classList.contains('is-closed')) {
        return targetEl;
      }
    } catch (e) {}
  }
  return null;
}

let modalesDelegacionInicializada = false;

function inicializarModales() {
  // Interceptar enlaces que abren modales (.modal o <dialog>), incluyendo elementos creados dinámicamente o por HTMX
  if (!modalesDelegacionInicializada) {
    modalesDelegacionInicializada = true;
    document.addEventListener('click', (e) => {
      const enlace = e.target.closest('a[href^="#"]');
      if (!enlace || enlace.hasAttribute('data-modal-close') || enlace.classList.contains('modal-close')) return;
      const hash = enlace.getAttribute('href');
      if (hash && hash.length > 1) {
        try {
          const targetModal = document.querySelector(hash);
          if (targetModal && (targetModal.classList.contains('modal') || targetModal.tagName === 'DIALOG' || targetModal.classList.contains('app-dialog'))) {
            e.preventDefault();
            abrirModal(targetModal, enlace);
          }
        } catch (err) {}
      }
    });
  }

  // Abrir modal si la página se cargó con un hash correspondiente a un modal o dialog
  if (window.location.hash) {
    try {
      const modalInicial = document.querySelector(window.location.hash);
      if (modalInicial && (modalInicial.classList.contains('modal') || modalInicial.tagName === 'DIALOG' || modalInicial.classList.contains('app-dialog'))) {
        abrirModal(modalInicial);
      }
    } catch (e) {}
  }

  // Reabrir modales automáticamente si traen data-reabrir="true" desde el servidor
  document.querySelectorAll('.modal[data-reabrir="true"], dialog[data-reabrir="true"], .app-dialog[data-reabrir="true"]').forEach(modalReabrir => {
    abrirModal(modalReabrir);
  });

  // Cierre con el botón "X" (.modal-close, [data-dialog-close]) o botones de descarte ([data-dismiss="modal"])
  document.querySelectorAll('.modal .modal-close, .modal [data-dismiss="modal"], .modal [data-modal-close], dialog [data-dialog-close], dialog .modal-close, .app-dialog [data-dialog-close], .app-dialog__close-btn, [data-dialog-close]').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      e.stopPropagation();
      const modal = btn.closest('dialog, .modal, .app-dialog');
      if (modal) {
        cerrarModal(modal);
      }
    });
  });

  // Cierre al cliquear en el fondo para .modal (evita que un doble clic rápido al abrir lo cierre al instante)
  document.querySelectorAll('.modal').forEach(modal => {
    modal.addEventListener('click', (e) => {
      if (e.target === modal) {
        const openedAt = Number(modal.dataset.openedAt || 0);
        if (Date.now() - openedAt < 250) return;
        cerrarModal(modal);
      }
    });
  });

  // Cierre al cliquear en el backdrop de <dialog class="app-dialog">
  document.querySelectorAll('dialog, .app-dialog').forEach(dlg => {
    dlg.addEventListener('click', (e) => {
      if (dlg.tagName === 'DIALOG') {
        const rect = dlg.getBoundingClientRect();
        const clickEnContenido = (
          rect.top <= e.clientY && e.clientY <= rect.top + rect.height &&
          rect.left <= e.clientX && e.clientX <= rect.left + rect.width
        );
        if (!clickEnContenido) {
          cerrarModal(dlg);
        }
      }
    });
  });

  // Manejo global de Escape y trampa de foco Tab para .modal
  document.addEventListener('keydown', (e) => {
    const modal = obtenerModalActivo();
    if (!modal) return;

    if (e.key === 'Escape') {
      e.preventDefault();
      cerrarModal(modal);
      return;
    }

    // Trampa de foco (solo necesaria para .modal emulado con CSS)
    if (e.key === 'Tab' && !modal.tagName.includes('DIALOG')) {
      const focusables = Array.from(modal.querySelectorAll(
        'a[href], button:not([disabled]), input:not([disabled]):not([type="hidden"]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'
      )).filter(el => el.offsetParent !== null);

      if (!focusables.length) return;
      const primero = focusables[0];
      const ultimo = focusables[focusables.length - 1];

      if (e.shiftKey) {
        if (document.activeElement === primero) {
          e.preventDefault();
          ultimo.focus();
        }
      } else {
        if (document.activeElement === ultimo) {
          e.preventDefault();
          primero.focus();
        }
      }
    }
  });
}

// =========================================================================
// TOASTS
// =========================================================================
function desvanecerToast(toast) {
  if (!toast || toast.dataset.desvaneciendo === 'true') return;
  toast.dataset.desvaneciendo = 'true';
  toast.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
  toast.style.opacity = '0';
  toast.style.transform = 'translateY(-12px)';
  setTimeout(() => toast.remove(), 400);
}

function vincularToast(toast, duracionMs = 5000) {
  if (!toast || toast.dataset.toastVinculado === 'true') return;
  toast.dataset.toastVinculado = 'true';

  const timer = setTimeout(() => {
    desvanecerToast(toast);
  }, duracionMs);

  const btnCerrar = toast.querySelector('.toast-close, .alert-close, .alert-dismiss-btn, [data-dismiss="toast"]');
  if (btnCerrar) {
    btnCerrar.addEventListener('click', (e) => {
      e.preventDefault();
      clearTimeout(timer);
      desvanecerToast(toast);
    });
  }
}

function inicializarToasts() {
  document.querySelectorAll('.toast-container .alert-feedback').forEach(toast => {
    vincularToast(toast, 5000);
  });
}

function mostrarToast(titulo, mensaje, tipo = 'info', duracionMs = 5000) {
  if (!mensaje && !titulo) return null;
  if (!mensaje) {
    mensaje = titulo;
    titulo = '';
  }

  const tipoNormalizado = ['success', 'warning', 'danger', 'error', 'info'].includes(tipo) ? tipo : 'info';
  let contenedor = document.querySelector('.toast-container');
  if (!contenedor) {
    contenedor = document.createElement('div');
    contenedor.className = 'toast-container';
    contenedor.setAttribute('aria-live', 'polite');
    document.body.appendChild(contenedor);
  }

  const esAlerta = tipoNormalizado === 'danger' || tipoNormalizado === 'error' || tipoNormalizado === 'warning';
  const iconoSvg = tipoNormalizado === 'success'
    ? '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>'
    : tipoNormalizado === 'warning'
      ? '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>'
      : (tipoNormalizado === 'danger' || tipoNormalizado === 'error')
        ? '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="15" y1="9" x2="9" y2="15"></line><line x1="9" y1="9" x2="15" y2="15"></line></svg>'
        : '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>';

  const toast = document.createElement('div');
  toast.className = `alert-feedback alert-feedback--${tipoNormalizado}`;
  toast.setAttribute('role', esAlerta ? 'alert' : 'status');
  toast.setAttribute('aria-live', esAlerta ? 'assertive' : 'polite');

  const iconWrap = document.createElement('div');
  iconWrap.className = 'alert-icon';
  iconWrap.setAttribute('aria-hidden', 'true');
  iconWrap.innerHTML = iconoSvg;

  const content = document.createElement('div');
  content.className = 'alert-content';
  if (titulo) {
    const titleEl = document.createElement('div');
    titleEl.className = 'alert-title';
    titleEl.textContent = titulo;
    content.appendChild(titleEl);
  }
  const msgEl = document.createElement('p');
  msgEl.className = 'alert-message';
  msgEl.textContent = mensaje;
  content.appendChild(msgEl);

  const btnCerrar = document.createElement('button');
  btnCerrar.type = 'button';
  btnCerrar.className = 'alert-dismiss-btn';
  btnCerrar.setAttribute('aria-label', 'Cerrar notificación');
  btnCerrar.innerHTML = '<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>';

  toast.append(iconWrap, content, btnCerrar);
  contenedor.appendChild(toast);
  vincularToast(toast, duracionMs);
  return toast;
}

// =========================================================================
// RESPONSIVE TABLES & SEARCH
// =========================================================================
function inicializarTablasResponsive() {
  if (typeof ResizeObserver === 'undefined') return;
  const ro = new ResizeObserver(entries => {
    for (const entry of entries) {
      const el = entry.target;
      if (el.scrollWidth > el.clientWidth) {
        el.setAttribute('tabindex', '0');
        el.setAttribute('role', 'region');
        const label = el.getAttribute('data-table-scroll-label') || 'Tabla de datos con desplazamiento horizontal';
        el.setAttribute('aria-label', label);
      } else {
        el.removeAttribute('tabindex');
        el.removeAttribute('role');
        el.removeAttribute('aria-label');
      }
    }
  });
  document.querySelectorAll('.table-responsive').forEach(el => ro.observe(el));
}

function inicializarBuscadores() {
  document.querySelectorAll('.search-bar').forEach(searchBar => {
    const input = searchBar.querySelector('.search-bar__input');
    const clearBtn = searchBar.querySelector('.search-bar__clear-btn');
    if (!input || !clearBtn) return;

    function syncClear() {
      if (input.value && input.value.trim().length > 0) {
        clearBtn.removeAttribute('hidden');
      } else {
        clearBtn.setAttribute('hidden', '');
      }
    }

    input.addEventListener('input', syncClear);
    clearBtn.addEventListener('click', () => {
      input.value = '';
      syncClear();
      input.focus();
      input.dispatchEvent(new Event('input', { bubbles: true }));
    });
    syncClear();
  });
}

function renderizarPaginasPaginacion(contenedor, paginaActual, totalPaginas, onSeleccionarPagina, maxSinElipsis = 5) {
  if (!contenedor) return;
  contenedor.innerHTML = '';
  if (totalPaginas <= 1) return;

  function crearBtn(num) {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `pagination-page-btn ${num === paginaActual ? 'is-active' : ''}`;
    btn.textContent = String(num);
    btn.setAttribute('aria-label', `Página ${num}`);
    if (num === paginaActual) {
      btn.setAttribute('aria-current', 'page');
    }
    btn.addEventListener('click', () => {
      if (num !== paginaActual && typeof onSeleccionarPagina === 'function') {
        onSeleccionarPagina(num);
      }
    });
    return btn;
  }

  function crearElipsis() {
    const span = document.createElement('span');
    span.className = 'pagination-ellipsis';
    span.textContent = '…';
    span.setAttribute('aria-hidden', 'true');
    return span;
  }

  if (totalPaginas <= maxSinElipsis) {
    for (let i = 1; i <= totalPaginas; i++) {
      contenedor.appendChild(crearBtn(i));
    }
    return;
  }

  contenedor.appendChild(crearBtn(1));
  if (paginaActual > 3) contenedor.appendChild(crearElipsis());

  const start = Math.max(2, paginaActual - 1);
  const end = Math.min(totalPaginas - 1, paginaActual + 1);
  for (let i = start; i <= end; i++) {
    contenedor.appendChild(crearBtn(i));
  }

  if (paginaActual < totalPaginas - 2) contenedor.appendChild(crearElipsis());
  contenedor.appendChild(crearBtn(totalPaginas));
}

function inicializarPaginacionGlobal() {
  document.addEventListener('change', (e) => {
    const select = e.target.closest('.pagination-size-select');
    if (!select || select.hasAttribute('hx-get') || select.hasAttribute('data-client-pagination') || e.defaultPrevented) return;
    // Evitar interferir con controladores ajax específicos de vista
    if (document.getElementById('workspace-table-container') || document.getElementById('ranking-content-fragment') || select.id === 'tamano-pagina') {
      return;
    }
    const nuevoTamano = select.value;
    const currentUrl = new URL(window.location.href);
    currentUrl.searchParams.set('size', nuevoTamano);
    currentUrl.searchParams.set('page', '0');
    window.location.href = currentUrl.toString();
  });
}

const GLOBAL_STATE_KEY = '__DONATRACK_UI_CORE_STATE__';

function obtenerEstadoGlobal() {
  const root = typeof globalThis !== 'undefined' ? globalThis : window;
  if (!root[GLOBAL_STATE_KEY]) {
    root[GLOBAL_STATE_KEY] = {
      inicializado: false,
      feedbackFormulariosInicializado: false,
      eventosAceptados: new WeakSet()
    };
  }
  return root[GLOBAL_STATE_KEY];
}

function obtenerRegionAnuncioEnvio() {
  let liveRegion = document.getElementById('ui-form-submit-live');
  if (!liveRegion && document.body) {
    liveRegion = document.createElement('div');
    liveRegion.id = 'ui-form-submit-live';
    liveRegion.className = 'sr-only';
    liveRegion.setAttribute('role', 'status');
    liveRegion.setAttribute('aria-live', 'polite');
    liveRegion.setAttribute('aria-atomic', 'true');
    document.body.appendChild(liveRegion);
  }
  return liveRegion;
}

function restaurarFormularioEnvio(form) {
  delete form.dataset.submitting;
  form.removeAttribute('aria-busy');

  form.querySelectorAll('button[type="submit"], button:not([type])').forEach(btn => {
    btn.disabled = false;
    btn.classList.remove('btn-loading');
    btn.removeAttribute('aria-busy');

    const autoSpinner = btn.querySelector('[data-auto-spinner="true"]');
    if (autoSpinner) {
      autoSpinner.remove();
    } else {
      const spinner = btn.querySelector('.btn-spinner');
      if (spinner) spinner.classList.add('is-hidden');
    }

    const icon = btn.querySelector('.btn-submit-icon, .btn-icon');
    if (icon) icon.classList.remove('is-hidden');

    if (btn.dataset.originalText !== undefined) {
      const textSpan = btn.querySelector('.btn-text');
      if (textSpan) {
        textSpan.textContent = btn.dataset.originalText;
      } else {
        btn.textContent = btn.dataset.originalText;
      }
      delete btn.dataset.originalText;
    }
  });
}

function inicializarFeedbackEnvioFormularios() {
  const estadoGlobal = obtenerEstadoGlobal();
  if (estadoGlobal.feedbackFormulariosInicializado) return;
  estadoGlobal.feedbackFormulariosInicializado = true;

  document.addEventListener('submit', (e) => {
    const form = e.target;
    if (!form || form.tagName !== 'FORM') return;
    if (e.defaultPrevented) return;
    if (estadoGlobal.eventosAceptados.has(e)) return;
    if (form.hasAttribute('data-no-loading') || form.hasAttribute('hx-post') || form.hasAttribute('data-delivery-form')) {
      return;
    }

    const metodo = (form.getAttribute('method') || 'get').trim().toLowerCase();
    if (metodo !== 'post') return;

    if (form.dataset.submitting === 'true') {
      e.preventDefault();
      return;
    }

    if (!form.noValidate && typeof form.checkValidity === 'function' && !form.checkValidity()) {
      return;
    }

    estadoGlobal.eventosAceptados.add(e);
    form.dataset.submitting = 'true';
    form.setAttribute('aria-busy', 'true');

    const submitBtn = (e.submitter && e.submitter.tagName === 'BUTTON')
      ? e.submitter
      : form.querySelector('button[type="submit"], button:not([type])');

    if (submitBtn && !submitBtn.disabled && !submitBtn.classList.contains('btn-loading')) {
      const textoCargando = submitBtn.dataset.loadingText || form.dataset.loadingText || 'Procesando...';
      submitBtn.classList.add('btn-loading');
      submitBtn.setAttribute('aria-busy', 'true');

      const textSpan = submitBtn.querySelector('.btn-text');
      const spinner = submitBtn.querySelector('.btn-spinner');
      const icon = submitBtn.querySelector('.btn-submit-icon, .btn-icon');

      if (textSpan) {
        submitBtn.dataset.originalText = textSpan.textContent;
        textSpan.textContent = textoCargando;
      } else {
        submitBtn.dataset.originalText = submitBtn.textContent;
        submitBtn.textContent = textoCargando;
      }

      if (spinner) {
        spinner.classList.remove('is-hidden');
      } else {
        const autoSpinner = document.createElement('span');
        autoSpinner.className = 'btn-spinner';
        autoSpinner.setAttribute('data-auto-spinner', 'true');
        autoSpinner.setAttribute('aria-hidden', 'true');
        submitBtn.prepend(autoSpinner);
      }

      if (icon) {
        icon.classList.add('is-hidden');
      }

      const liveRegion = obtenerRegionAnuncioEnvio();
      if (liveRegion) {
        liveRegion.textContent = textoCargando;
      }
    }

    const botonesSubmit = form.querySelectorAll('button[type="submit"], button:not([type])');
    setTimeout(() => {
      botonesSubmit.forEach(btn => {
        btn.disabled = true;
      });
    }, 0);
  });

  window.addEventListener('pageshow', (event) => {
    if (!event.persisted) return;
    document.querySelectorAll('form[data-submitting="true"]').forEach(restaurarFormularioEnvio);
  });
}

// =========================================================================
// VISOR GLOBAL DE FOTOS DE DONACIONES / ENTREGAS ([data-foto-preview])
// =========================================================================
let visorFotosInicializado = false;

function obtenerOCrearDialogoFoto() {
  let dlg = document.getElementById('modal-visor-foto-global');
  if (dlg) return dlg;

  dlg = document.createElement('dialog');
  dlg.id = 'modal-visor-foto-global';
  dlg.className = 'app-dialog app-dialog--foto';
  dlg.setAttribute('aria-labelledby', 'visor-foto-titulo');
  dlg.innerHTML = `
    <div class="app-dialog__content">
      <div class="app-dialog__header">
        <h2 id="visor-foto-titulo" class="app-dialog__title">Foto de la donación</h2>
        <button type="button" class="app-dialog__close-btn app-dialog__close-btn--hit" data-dialog-close aria-label="Cerrar vista ampliada de la foto">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
      </div>
      <div class="app-dialog__body foto-lightbox__body">
        <figure class="foto-lightbox__figure">
          <img id="visor-foto-img" class="foto-lightbox__img" src="" alt="Fotografía de la donación">
          <figcaption id="visor-foto-subtitulo" class="foto-lightbox__caption"></figcaption>
        </figure>
        <p id="visor-foto-error" class="foto-lightbox__error is-hidden" role="alert">
          No se pudo cargar la imagen. Probá abrirla en una nueva pestaña.
        </p>
      </div>
      <div class="app-dialog__footer foto-lightbox__footer">
        <a id="visor-foto-enlace" class="btn btn-outline" href="#" target="_blank" rel="noopener noreferrer">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
            <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"></path>
            <polyline points="15 3 21 3 21 9"></polyline>
            <line x1="10" y1="14" x2="21" y2="3"></line>
          </svg>
          Abrir en nueva pestaña
        </a>
        <button type="button" class="btn btn-primary" data-dialog-close>Cerrar</button>
      </div>
    </div>
  `;

  dlg.querySelectorAll('[data-dialog-close]').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      e.stopPropagation();
      cerrarModal(dlg);
    });
  });

  dlg.addEventListener('click', (e) => {
    const rect = dlg.getBoundingClientRect();
    const clickEnContenido = (
      rect.top <= e.clientY && e.clientY <= rect.top + rect.height &&
      rect.left <= e.clientX && e.clientX <= rect.left + rect.width
    );
    if (!clickEnContenido) {
      cerrarModal(dlg);
    }
  });

  const img = dlg.querySelector('#visor-foto-img');
  const errEl = dlg.querySelector('#visor-foto-error');
  if (img && errEl) {
    img.addEventListener('error', () => {
      img.classList.add('is-hidden');
      errEl.classList.remove('is-hidden');
    });
    img.addEventListener('load', () => {
      img.classList.remove('is-hidden');
      errEl.classList.add('is-hidden');
    });
  }

  document.body.appendChild(dlg);
  return dlg;
}

function abrirVisorFoto(url, titulo = 'Foto de la donación', subtitulo = '', trigger = null) {
  if (!url) return;
  const dlg = obtenerOCrearDialogoFoto();
  const tituloEl = dlg.querySelector('#visor-foto-titulo');
  const subtituloEl = dlg.querySelector('#visor-foto-subtitulo');
  const imgEl = dlg.querySelector('#visor-foto-img');
  const errEl = dlg.querySelector('#visor-foto-error');
  const enlaceEl = dlg.querySelector('#visor-foto-enlace');

  if (tituloEl) tituloEl.textContent = titulo || 'Foto de la donación';
  if (subtituloEl) {
    subtituloEl.textContent = subtitulo || '';
    subtituloEl.classList.toggle('is-hidden', !subtitulo);
  }
  if (errEl) errEl.classList.add('is-hidden');
  if (imgEl) {
    imgEl.classList.remove('is-hidden');
    imgEl.alt = subtitulo ? `${titulo} — ${subtitulo}` : (titulo || 'Foto de la donación');
    imgEl.src = url;
  }
  if (enlaceEl) {
    enlaceEl.href = url;
  }

  abrirModal(dlg, trigger);
}

function crearIconoFotoSvg() {
  const svgNS = 'http://www.w3.org/2000/svg';
  const svg = document.createElementNS(svgNS, 'svg');
  svg.setAttribute('width', '20');
  svg.setAttribute('height', '20');
  svg.setAttribute('aria-hidden', 'true');
  svg.setAttribute('focusable', 'false');
  const use = document.createElementNS(svgNS, 'use');
  use.setAttribute('href', '/images/icons/sprite.svg#image');
  svg.appendChild(use);
  return svg;
}

function crearBotonVerFoto({
  url,
  titulo = 'Foto de la donación',
  subtitulo = '',
  ariaLabel = 'Ver foto ampliada',
  variante = 'icon'
} = {}) {
  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = variante === 'thumb' ? 'btn-ver-foto btn-ver-foto--thumb' : 'btn-ver-foto';
  btn.title = 'Ver foto ampliada';
  btn.setAttribute('aria-label', ariaLabel);
  btn.setAttribute('data-foto-preview', url || '');
  btn.setAttribute('data-foto-titulo', titulo);
  if (subtitulo) {
    btn.setAttribute('data-foto-subtitulo', subtitulo);
  }

  if (variante === 'thumb' && url) {
    const img = document.createElement('img');
    img.className = 'btn-ver-foto__img';
    img.src = url;
    img.alt = '';
    img.width = 52;
    img.height = 52;
    img.loading = 'lazy';
    img.decoding = 'async';
    img.addEventListener('error', () => {
      btn.classList.remove('btn-ver-foto--thumb');
      btn.replaceChildren(crearIconoFotoSvg());
    }, { once: true });
    btn.appendChild(img);
  } else {
    btn.appendChild(crearIconoFotoSvg());
  }

  return btn;
}

function inicializarVisorFotos() {
  if (visorFotosInicializado) return;
  visorFotosInicializado = true;

  document.addEventListener('click', (e) => {
    const trigger = e.target.closest('[data-foto-preview]');
    if (!trigger) return;
    const url = (trigger.getAttribute('data-foto-preview') || '').trim();
    if (!url) return;
    e.preventDefault();
    const titulo = trigger.getAttribute('data-foto-titulo') || 'Foto de la donación';
    const subtitulo = trigger.getAttribute('data-foto-subtitulo') || '';
    abrirVisorFoto(url, titulo, subtitulo, trigger);
  });
}

function inicializarTodo() {
  inicializarTabs();
  inicializarModales();
  inicializarToasts();
  inicializarTablasResponsive();
  inicializarBuscadores();
  inicializarPaginacionGlobal();
  inicializarFeedbackEnvioFormularios();
  inicializarVisorFotos();
}

// API Exportable
export const UICore = {
  abrirModal,
  cerrarModal,
  obtenerModalActivo,
  inicializarTabs,
  vincularTablistAccesible,
  inicializarModales,
  inicializarToasts,
  mostrarToast,
  inicializarTablasResponsive,
  inicializarBuscadores,
  renderizarPaginasPaginacion,
  inicializarPaginacionGlobal,
  inicializarFeedbackEnvioFormularios,
  abrirVisorFoto,
  crearBotonVerFoto,
  inicializarVisorFotos,
  inicializarTodo
};

export {
  abrirModal,
  cerrarModal,
  obtenerModalActivo,
  inicializarTabs,
  vincularTablistAccesible,
  inicializarModales,
  inicializarToasts,
  mostrarToast,
  inicializarTablasResponsive,
  inicializarBuscadores,
  renderizarPaginasPaginacion,
  inicializarPaginacionGlobal,
  inicializarFeedbackEnvioFormularios,
  abrirVisorFoto,
  crearBotonVerFoto,
  inicializarVisorFotos,
  inicializarTodo
};

if (typeof window !== 'undefined') {
  window.UICore = UICore;
}

function inicializarUnaVez() {
  const estadoGlobal = obtenerEstadoGlobal();
  if (estadoGlobal.inicializado) return;
  estadoGlobal.inicializado = true;
  inicializarTodo();
}

// Inicialización automática según estado del ciclo de vida del DOM
if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', inicializarUnaVez);
} else {
  inicializarUnaVez();
}
