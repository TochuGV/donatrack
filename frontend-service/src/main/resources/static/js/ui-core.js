/**
 * UI Core - Componentes y comportamientos globales y accesibles (WAI-ARIA).
 * Agrupa la gestión agnóstica de:
 *  1. Tabs / Pestañas accesibles (WAI-ARIA Tabs pattern con navegación por teclado).
 *  2. Modales accesibles (Diálogos, apertura, cierre, focus trap y restauración de foco).
 *  3. Toasts y Notificaciones flotantes con auto-cierre accesible.
 */

(function () {
  'use strict';

  // =========================================================================
  // 1. TABS ACCESIBLES (WAI-ARIA Tabs Design Pattern)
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
  // 2. MODALES ACCESIBLES (WAI-ARIA Dialog Modal Pattern)
  // =========================================================================
  let triggerModalActivo = null;

  function abrirModal(modal, trigger = null) {
    if (!modal) return;
    if (trigger) {
      triggerModalActivo = trigger;
    }
    modal.classList.remove('is-closed');
    modal.classList.add('is-active');

    // Focus al primer elemento interactivo
    setTimeout(() => {
      const primerEnfocable = modal.querySelector(
        'input:not([type="hidden"]):not([disabled]), select:not([disabled]), textarea:not([disabled]), button:not([disabled]), a[href], [tabindex]:not([tabindex="-1"])'
      );
      if (primerEnfocable) {
        primerEnfocable.focus();
      }
    }, 50);
  }

  function cerrarModal(modal) {
    if (!modal) return;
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
    // 1. Modal activo explícito
    const activoPorClase = document.querySelector('.modal.is-active:not(.is-closed)');
    if (activoPorClase) return activoPorClase;

    // 2. Modal por hash en URL si no fue cerrado
    if (window.location.hash) {
      try {
        const targetEl = document.querySelector(window.location.hash);
        if (targetEl && targetEl.classList.contains('modal') && !targetEl.classList.contains('is-closed')) {
          return targetEl;
        }
      } catch (e) {}
    }
    return null;
  }

  function inicializarModales() {
    // Interceptar enlaces que abren modales
    document.querySelectorAll('a[href^="#"]').forEach(enlace => {
      const hash = enlace.getAttribute('href');
      if (hash && hash.length > 1) {
        try {
          const targetModal = document.querySelector(hash);
          if (targetModal && targetModal.classList.contains('modal')) {
            enlace.addEventListener('click', (e) => {
              e.preventDefault();
              abrirModal(targetModal, enlace);
            });
          }
        } catch (e) {}
      }
    });

    // Abrir modal si la página se cargó con un hash correspondiente a un modal
    if (window.location.hash) {
      try {
        const modalInicial = document.querySelector(window.location.hash);
        if (modalInicial && modalInicial.classList.contains('modal')) {
          abrirModal(modalInicial);
        }
      } catch (e) {}
    }

    // Reabrir modales automáticamente si traen data-reabrir="true" desde el servidor
    document.querySelectorAll('.modal[data-reabrir="true"]').forEach(modalReabrir => {
      abrirModal(modalReabrir);
    });

    // Cierre con el botón "X" (.modal-close) o botones de descarte ([data-dismiss="modal"])
    document.querySelectorAll('.modal .modal-close, .modal [data-dismiss="modal"], .modal [data-modal-close]').forEach(btn => {
      btn.addEventListener('click', (e) => {
        e.preventDefault();
        e.stopPropagation();
        cerrarModal(btn.closest('.modal'));
      });
    });

    // Cierre al cliquear en el fondo oscuro (backdrop)
    document.querySelectorAll('.modal').forEach(modal => {
      modal.addEventListener('click', (e) => {
        if (e.target === modal) {
          cerrarModal(modal);
        }
      });
    });

    // Manejo global de Escape y trampa de foco dentro del modal
    document.addEventListener('keydown', (e) => {
      const modal = obtenerModalActivo();
      if (!modal) return;

      if (e.key === 'Escape') {
        e.preventDefault();
        cerrarModal(modal);
        return;
      }

      if (e.key === 'Tab') {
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
  // 3. AUTO-CIERRE TEMPORAL DE NOTIFICACIONES TOAST
  // =========================================================================
  function inicializarToasts() {
    document.querySelectorAll('.toast-container .alert-feedback').forEach(toast => {
      const timer = setTimeout(() => {
        desvanecerToast(toast);
      }, 6000);

      const btnCerrar = toast.querySelector('.toast-close, .alert-close, [data-dismiss="toast"]');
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

  // Exponer API global limpia para interoperabilidad
  window.UICore = {
    abrirModal,
    cerrarModal,
    obtenerModalActivo
  };

  // Inicialización segura según estado del DOM
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', () => {
      inicializarTabs();
      inicializarModales();
      inicializarToasts();
    });
  } else {
    inicializarTabs();
    inicializarModales();
    inicializarToasts();
  }
})();
