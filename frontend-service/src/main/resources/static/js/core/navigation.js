import { initThemeToggle } from './theme.js';
import './ui-core.js';

function initNavigation() {
  initThemeToggle();

  // 1. Menú de perfil autenticado (extraído de menu-perfil.js)
  const triggers = document.querySelectorAll('.profile-menu-trigger');
  triggers.forEach((trigger) => {
    if (trigger.dataset.menuInitialized === 'true') return;
    trigger.dataset.menuInitialized = 'true';
    const wrapper = trigger.closest('.profile-menu');
    const panel = wrapper ? wrapper.querySelector('.profile-menu-panel') : null;
    if (!wrapper || !panel) return;
    function setOpen(open) {
      trigger.setAttribute('aria-expanded', open ? 'true' : 'false');
      panel.classList.toggle('is-open', open);
    }
    trigger.addEventListener('click', (e) => {
      e.stopPropagation();
      const isOpen = trigger.getAttribute('aria-expanded') === 'true';
      setOpen(!isOpen);
    });
    document.addEventListener('click', (e) => {
      if (trigger.getAttribute('aria-expanded') === 'true' && !wrapper.contains(e.target)) {
        setOpen(false);
      }
    });
    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape' && trigger.getAttribute('aria-expanded') === 'true') {
        setOpen(false);
        trigger.focus();
      }
    });
  });

  // 2. Menús móviles accesibles (público y dashboards)
  const menuButtons = document.querySelectorAll('.menu-toggle[aria-controls]');
  menuButtons.forEach((menuBtn) => {
    if (menuBtn.dataset.menuInitialized === 'true') return;
    menuBtn.dataset.menuInitialized = 'true';
    const targetId = menuBtn.getAttribute('aria-controls');
    const navMenu = document.getElementById(targetId);
    if (!navMenu) return;

    function setMenuOpen(open, restoreFocus = false) {
      menuBtn.setAttribute('aria-expanded', open ? 'true' : 'false');
      menuBtn.setAttribute('aria-label', open ? 'Cerrar menú de navegación' : 'Abrir menú de navegación');
      navMenu.classList.toggle('is-open', open);
      if (!open && restoreFocus) {
        menuBtn.focus();
      }
    }

    menuBtn.addEventListener('click', () => {
      const isOpen = menuBtn.getAttribute('aria-expanded') === 'true';
      setMenuOpen(!isOpen);
    });

    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape' && menuBtn.getAttribute('aria-expanded') === 'true') {
        e.preventDefault();
        setMenuOpen(false, true);
      }
    });

    navMenu.querySelectorAll('a').forEach((link) => {
      link.addEventListener('click', () => {
        if (menuBtn.getAttribute('aria-expanded') === 'true') {
          setMenuOpen(false);
        }
      });
    });
  });
}

if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', initNavigation);
} else {
  initNavigation();
}
