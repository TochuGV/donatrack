/**
 * DonaTrack - Registro de Entidad Beneficiaria
 * Lógica de cliente, accesibilidad, autocompletado y copiado de credenciales.
 */
document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('form-entidad-beneficiaria') || document.getElementById('registro-entidad-form');
  const submitBtn = document.getElementById('btn-submit-registro');
  const copyBtn = document.getElementById('btn-copy-password');
  const syncUserCheckbox = document.getElementById('sync-email-username');
  const contactTypeSelect = document.getElementById('medio-contacto-tipo');
  const contactValInput = document.getElementById('medio-contacto-valor');
  const usernameInput = document.getElementById('nombre-usuario');

  // --------------------------------------------------------------------------
  // Sincronización de Correo con Nombre de Usuario
  // --------------------------------------------------------------------------
  if (syncUserCheckbox && contactValInput && usernameInput) {
    function actualizarSincronizacion() {
      if (syncUserCheckbox.checked) {
        usernameInput.value = contactValInput.value.trim().toLowerCase();
        usernameInput.readOnly = true;
      } else {
        usernameInput.readOnly = false;
      }
    }

    syncUserCheckbox.addEventListener('change', actualizarSincronizacion);

    contactValInput.addEventListener('input', () => {
      if (syncUserCheckbox.checked) {
        usernameInput.value = contactValInput.value.trim().toLowerCase();
      }
    });

    if (contactTypeSelect) {
      contactTypeSelect.addEventListener('change', () => {
        if (contactTypeSelect.value !== 'CORREO') {
          syncUserCheckbox.checked = false;
          usernameInput.readOnly = false;
          syncUserCheckbox.parentElement.style.opacity = '0.5';
        } else {
          syncUserCheckbox.parentElement.style.opacity = '1';
        }
      });
    }
  }

  // --------------------------------------------------------------------------
  // Copiar Contraseña Provisoria al Portapapeles
  // --------------------------------------------------------------------------
  if (copyBtn) {
    copyBtn.addEventListener('click', async () => {
      const passwordText = copyBtn.getAttribute('data-clipboard-text') || '';
      if (!passwordText) return;

      try {
        await navigator.clipboard.writeText(passwordText);
        const originalHtml = copyBtn.innerHTML;
        copyBtn.innerHTML = `
          <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"></polyline></svg>
          <span>¡Copiado!</span>
        `;
        copyBtn.style.borderColor = 'var(--brand-green, #5fb65c)';
        copyBtn.style.color = 'var(--brand-green, #5fb65c)';

        setTimeout(() => {
          copyBtn.innerHTML = originalHtml;
          copyBtn.style.borderColor = '';
          copyBtn.style.color = '';
        }, 2500);
      } catch (err) {
        console.warn('No se pudo copiar automáticamente:', err);
      }
    });
  }

  // --------------------------------------------------------------------------
  // Envío de Formulario y Estado de Carga
  // --------------------------------------------------------------------------
  if (form && submitBtn) {
    form.addEventListener('submit', () => {
      // Activar spinner visual en el botón de submit durante el despacho
      submitBtn.classList.add('btn-loading');
      const textSpan = submitBtn.querySelector('.btn-text');
      const spinner = submitBtn.querySelector('.btn-spinner');

      if (textSpan) textSpan.textContent = 'Registrando entidad...';
      if (spinner) spinner.classList.remove('is-hidden');
    });

    // Limpiar clases de error reactivamente al editar
    form.querySelectorAll('input, select').forEach((el) => {
      el.addEventListener('input', () => {
        el.classList.remove('is-invalid');
        const group = el.closest('.form-group');
        if (group) {
          const feedback = group.querySelector('.invalid-feedback');
          if (feedback) feedback.style.display = 'none';
        }
      });
    });
  }
});