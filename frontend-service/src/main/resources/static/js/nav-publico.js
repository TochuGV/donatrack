(() => {
  'use strict';

  const menuBtn = document.querySelector('[aria-controls="public-nav-menu"]');
  const navMenu = document.getElementById('public-nav-menu');

  if (!menuBtn || !navMenu || menuBtn.dataset.menuInitialized === 'true') return;
  menuBtn.dataset.menuInitialized = 'true';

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
})();
