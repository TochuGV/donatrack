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
function inicializarToasts() {
  document.querySelectorAll('.toast-container .alert-feedback').forEach(toast => {
    const timer = setTimeout(() => {
      desvanecerToast(toast);
    }, 5000);

    const btnCerrar = toast.querySelector('.toast-close, .alert-close, .alert-dismiss-btn, [data-dismiss="toast"]');
    if (btnCerrar) {
      btnCerrar.addEventListener('click', (e) => {
        e.preventDefault();
        clearTimeout(timer);
        desvanecerToast(toast);
      });
    }
  });

  function desvanecerToast(toast) {
    toast.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
    toast.style.opacity = '0';
    toast.style.transform = 'translateY(-12px)';
    setTimeout(() => toast.remove(), 400);
  }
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

function inicializarPaginacionGlobal() {
  document.addEventListener('change', (e) => {
    const select = e.target.closest('.pagination-size-select');
    if (!select || select.hasAttribute('hx-get') || e.defaultPrevented) return;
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

function inicializarTodo() {
  inicializarTabs();
  inicializarModales();
  inicializarToasts();
  inicializarTablasResponsive();
  inicializarBuscadores();
  inicializarPaginacionGlobal();
}

// API Exportable
export const UICore = {
  abrirModal,
  cerrarModal,
  obtenerModalActivo,
  inicializarTabs,
  inicializarModales,
  inicializarToasts,
  inicializarTablasResponsive,
  inicializarBuscadores,
  inicializarPaginacionGlobal,
  inicializarTodo
};

export {
  abrirModal,
  cerrarModal,
  obtenerModalActivo,
  inicializarTabs,
  inicializarModales,
  inicializarToasts,
  inicializarTablasResponsive,
  inicializarBuscadores,
  inicializarPaginacionGlobal,
  inicializarTodo
};

if (typeof window !== 'undefined') {
  window.UICore = UICore;
}

// Inicialización automática según estado del ciclo de vida del DOM
if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', inicializarTodo);
} else {
  inicializarTodo();
}
