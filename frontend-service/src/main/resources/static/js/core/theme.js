const STORAGE_KEY = 'donatrack-theme';

export function getTheme() {
  const current = document.documentElement.getAttribute('data-theme');
  if (current === 'light' || current === 'dark') {
    return current;
  }
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    if (stored === 'light' || stored === 'dark') {
      return stored;
    }
    if (window.matchMedia && window.matchMedia('(prefers-color-scheme: light)').matches) {
      return 'light';
    }
  } catch (e) {
    // Ignore storage errors
  }
  return 'dark';
}

export function setTheme(theme, persist = true) {
  const normalized = theme === 'light' ? 'light' : 'dark';
  document.documentElement.setAttribute('data-theme', normalized);
  document.documentElement.classList.toggle('theme-dark', normalized === 'dark');
  document.documentElement.classList.toggle('theme-light', normalized === 'light');
  if (document.body) {
    document.body.classList.toggle('theme-dark', normalized === 'dark');
    document.body.classList.toggle('theme-light', normalized === 'light');
  }
  if (persist) {
    try {
      localStorage.setItem(STORAGE_KEY, normalized);
    } catch (e) {
      // Ignore storage errors
    }
  }
  syncThemeToggleButtons(normalized);
  window.dispatchEvent(new CustomEvent('donatrack:themechange', {
    detail: { theme: normalized }
  }));
}

export function toggleTheme() {
  const next = getTheme() === 'dark' ? 'light' : 'dark';
  setTheme(next, true);
  return next;
}

function syncThemeToggleButtons(theme) {
  const isLight = theme === 'light';
  const labelText = isLight ? 'Modo oscuro' : 'Modo claro';
  const actionLabel = isLight ? 'Cambiar a modo oscuro' : 'Cambiar a modo claro';

  const buttons = document.querySelectorAll('[data-theme-toggle], .js-theme-toggle');
  buttons.forEach(btn => {
    btn.setAttribute('aria-pressed', isLight ? 'true' : 'false');
    btn.setAttribute('aria-label', actionLabel);
    btn.setAttribute('title', actionLabel);
    const labelEl = btn.querySelector('.js-theme-toggle-label');
    if (labelEl) {
      labelEl.textContent = labelText;
    }
  });
}

export function initThemeToggle() {
  syncThemeToggleButtons(getTheme());

  if (window.matchMedia) {
    const mediaQuery = window.matchMedia('(prefers-color-scheme: light)');
    const handleSystemChange = (e) => {
      try {
        if (!localStorage.getItem(STORAGE_KEY)) {
          setTheme(e.matches ? 'light' : 'dark', false);
        }
      } catch (err) {}
    };
    if (mediaQuery.addEventListener) {
      mediaQuery.addEventListener('change', handleSystemChange);
    } else if (mediaQuery.addListener) {
      mediaQuery.addListener(handleSystemChange);
    }
  }

  document.querySelectorAll('[data-theme-toggle], .js-theme-toggle').forEach(btn => {
    if (btn.dataset.themeBound === 'true') return;
    btn.dataset.themeBound = 'true';
    btn.addEventListener('click', () => {
      toggleTheme();
    });
  });
}
