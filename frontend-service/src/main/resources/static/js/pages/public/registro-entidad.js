/**
 * DonaTrack - Registro de Entidad Beneficiaria
 * Lógica de cliente, validación preventiva (email/teléfono), prefijo +54 dinámico, accesibilidad y copiado de credenciales.
 */
document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('form-entidad-beneficiaria') || document.getElementById('registro-entidad-form');
  const submitBtn = document.getElementById('btn-submit-registro');
  const copyBtn = document.getElementById('btn-copy-password');
  const syncUserCheckbox = document.getElementById('sync-telefono-username');
  const phoneInput = document.getElementById('telefono');
  const usernameInput = document.getElementById('nombre-usuario');
  const contactTypeSelect = document.getElementById('medio-contacto-tipo');
  const contactValueInput = document.getElementById('medio-contacto-valor');
  const contactPhonePrefix = document.getElementById('contacto-phone-prefix');

  const EMAIL_REGEX = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
  const PHONE_REGEX = /^[+]?[0-9\s()-]{6,20}$/;

  // --------------------------------------------------------------------------
  // Sincronización de Teléfono Institucional con Nombre de Usuario
  // --------------------------------------------------------------------------
  if (syncUserCheckbox && phoneInput && usernameInput) {
    function actualizarSincronizacion() {
      if (syncUserCheckbox.checked) {
        usernameInput.value = phoneInput.value.trim().replace(/\s+/g, '');
        usernameInput.readOnly = true;
        limpiarErrorCampo(usernameInput);
      } else {
        usernameInput.readOnly = false;
      }
    }

    syncUserCheckbox.addEventListener('change', actualizarSincronizacion);

    phoneInput.addEventListener('input', () => {
      if (syncUserCheckbox.checked) {
        usernameInput.value = phoneInput.value.trim().replace(/\s+/g, '');
        limpiarErrorCampo(usernameInput);
      }
    });
  }

  // --------------------------------------------------------------------------
  // Adaptación dinámica de Medio de Contacto según el tipo (Correo vs WhatsApp/SMS)
  // --------------------------------------------------------------------------
  function actualizarAtributosContacto() {
    if (!contactTypeSelect || !contactValueInput) return;
    const tipo = contactTypeSelect.value;

    if (tipo === 'CORREO') {
      contactValueInput.type = 'email';
      contactValueInput.inputMode = 'email';
      contactValueInput.placeholder = 'Ej: contacto@comedor.org';
      contactValueInput.autocomplete = 'email';
      if (contactPhonePrefix) {
        contactPhonePrefix.classList.add('is-hidden');
      }
    } else {
      contactValueInput.type = 'tel';
      contactValueInput.inputMode = 'tel';
      contactValueInput.placeholder = 'Ej: 11 4455-6677';
      contactValueInput.autocomplete = 'tel';
      if (contactPhonePrefix) {
        contactPhonePrefix.classList.remove('is-hidden');
      }
    }
  }

  if (contactTypeSelect && contactValueInput) {
    actualizarAtributosContacto();
    contactTypeSelect.addEventListener('change', () => {
      actualizarAtributosContacto();
      if (contactValueInput.value.trim().length > 0) {
        validarMedioContacto();
      } else {
        limpiarErrorCampo(contactValueInput);
      }
    });
  }

  // --------------------------------------------------------------------------
  // Helpers de Feedback Visual (Campo en rojo + mensaje inline + Toast estándar)
  // --------------------------------------------------------------------------
  function obtenerOCrearSpanError(input) {
    const group = input.closest('.form-group');
    if (!group) return null;

    const errorId = `error-${input.id || input.name}`;
    let span = document.getElementById(errorId) || group.querySelector('.invalid-feedback:not(#error-medioContactoTipo)');

    if (!span) {
      span = document.createElement('span');
      span.id = errorId;
      span.className = 'invalid-feedback';
      span.setAttribute('role', 'alert');
      group.appendChild(span);
    }
    return span;
  }

  function marcarErrorCampo(input, mensaje) {
    if (!input) return;
    input.classList.add('is-invalid');
    input.setAttribute('aria-invalid', 'true');

    const span = obtenerOCrearSpanError(input);
    if (span) {
      span.textContent = mensaje;
      span.style.display = 'block';
      if (span.id) {
        input.setAttribute('aria-describedby', span.id);
      }
    }
  }

  function limpiarErrorCampo(input) {
    if (!input) return;
    input.classList.remove('is-invalid');
    input.removeAttribute('aria-invalid');

    const group = input.closest('.form-group');
    if (group) {
      const span = group.querySelector(`#error-${input.id}`) || group.querySelector('.invalid-feedback:not(#error-medioContactoTipo)');
      if (span) {
        span.textContent = '';
        span.style.display = 'none';
      }
    }
  }

  function mostrarToastErrores(errores) {
    if (!errores || errores.length === 0) return;

    let toastContainer = document.getElementById('toast-container') || document.querySelector('.toast-container');
    if (!toastContainer) {
      toastContainer = document.createElement('aside');
      toastContainer.id = 'toast-container';
      toastContainer.className = 'toast-container';
      toastContainer.setAttribute('aria-live', 'polite');
      const gridContainer = document.querySelector('main .grid-container') || document.body;
      gridContainer.prepend(toastContainer);
    }

    toastContainer.innerHTML = '';

    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert-feedback alert-feedback--danger';
    alertDiv.setAttribute('role', 'alert');
    alertDiv.setAttribute('aria-live', 'polite');

    const iconDiv = document.createElement('div');
    iconDiv.className = 'alert-icon';
    iconDiv.setAttribute('aria-hidden', 'true');
    iconDiv.innerHTML = `
      <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"></circle>
        <line x1="15" y1="9" x2="9" y2="15"></line>
        <line x1="9" y1="9" x2="15" y2="15"></line>
      </svg>
    `;

    const contentDiv = document.createElement('div');
    contentDiv.className = 'alert-content';

    const titleDiv = document.createElement('div');
    titleDiv.className = 'alert-title';
    titleDiv.textContent = 'Revisá los datos ingresados';

    const msgP = document.createElement('p');
    msgP.className = 'alert-message';
    msgP.textContent = `Se detectaron ${errores.length} inconsistencia(s) en el formulario:`;

    const ul = document.createElement('ul');
    ul.className = 'alert-error-list';
    errores.forEach((errText) => {
      const li = document.createElement('li');
      li.textContent = errText;
      ul.appendChild(li);
    });

    contentDiv.appendChild(titleDiv);
    contentDiv.appendChild(msgP);
    contentDiv.appendChild(ul);

    const dismissBtn = document.createElement('button');
    dismissBtn.type = 'button';
    dismissBtn.className = 'alert-dismiss-btn';
    dismissBtn.setAttribute('aria-label', 'Cerrar notificación');
    dismissBtn.innerHTML = `<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>`;
    dismissBtn.addEventListener('click', () => alertDiv.remove());

    alertDiv.appendChild(iconDiv);
    alertDiv.appendChild(contentDiv);
    alertDiv.appendChild(dismissBtn);

    toastContainer.appendChild(alertDiv);
  }

  // --------------------------------------------------------------------------
  // Reglas de Validación de Campos
  // --------------------------------------------------------------------------
  function validarMedioContacto() {
    if (!contactValueInput || !contactTypeSelect) return null;
    const valor = contactValueInput.value.trim();
    const tipo = contactTypeSelect.value;

    if (!valor) {
      const msg = tipo === 'CORREO'
        ? 'El correo electrónico del referente es obligatorio (ej: contacto@comedor.org)'
        : 'El número de contacto del referente es obligatorio (ej: 11 4455-6677)';
      marcarErrorCampo(contactValueInput, msg);
      return msg;
    }

    if (tipo === 'CORREO' && !EMAIL_REGEX.test(valor)) {
      const msg = 'Ingresá un correo electrónico válido con "@" y dominio (ej: contacto@comedor.org)';
      marcarErrorCampo(contactValueInput, msg);
      return msg;
    }

    if ((tipo === 'WHATSAPP' || tipo === 'SMS') && !PHONE_REGEX.test(valor)) {
      const msg = 'Ingresá el código de área y número sin el +54, entre 6 y 15 dígitos (ej: 11 4455-6677)';
      marcarErrorCampo(contactValueInput, msg);
      return msg;
    }

    limpiarErrorCampo(contactValueInput);
    return null;
  }

  function validarTelefonoInstitucional() {
    if (!phoneInput) return null;
    const valor = phoneInput.value.trim();
    if (!valor) {
      const msg = 'El teléfono institucional es obligatorio (ej: 11 4567-8900)';
      marcarErrorCampo(phoneInput, msg);
      return msg;
    }
    if (!PHONE_REGEX.test(valor)) {
      const msg = 'Ingresá el código de área y número sin el +54, entre 6 y 15 dígitos (ej: 11 4567-8900)';
      marcarErrorCampo(phoneInput, msg);
      return msg;
    }
    limpiarErrorCampo(phoneInput);
    return null;
  }

  function validarCampoRequerido(input, mensajeVacio, validacionExtra) {
    if (!input) return null;
    if (input.type === 'checkbox') {
      if (!input.checked) {
        marcarErrorCampo(input, mensajeVacio);
        return mensajeVacio;
      }
      limpiarErrorCampo(input);
      return null;
    }

    const valor = input.value.trim();
    if (!valor) {
      marcarErrorCampo(input, mensajeVacio);
      return mensajeVacio;
    }

    if (validacionExtra) {
      const errorExtra = validacionExtra(valor);
      if (errorExtra) {
        marcarErrorCampo(input, errorExtra);
        return errorExtra;
      }
    }

    limpiarErrorCampo(input);
    return null;
  }

  if (contactValueInput) {
    contactValueInput.addEventListener('blur', () => {
      if (contactValueInput.value.trim().length > 0) {
        validarMedioContacto();
      }
    });
  }

  if (phoneInput) {
    phoneInput.addEventListener('blur', () => {
      if (phoneInput.value.trim().length > 0) {
        validarTelefonoInstitucional();
      }
    });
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

        setTimeout(() => {
          copyBtn.innerHTML = originalHtml;
        }, 2500);
      } catch (err) {
        console.warn('No se pudo copiar automáticamente:', err);
      }
    });
  }

  // --------------------------------------------------------------------------
  // Envío de Formulario, Validación en Cliente y Estado de Carga
  // --------------------------------------------------------------------------
  if (form && submitBtn) {
    form.addEventListener('submit', (e) => {
      const errores = [];

      const errRazonSocial = validarCampoRequerido(
        document.getElementById('razonSocial'),
        'La razón social es obligatoria (ej: Comedor Los Bajitos)'
      );
      if (errRazonSocial) errores.push(errRazonSocial);

      const errTelefono = validarTelefonoInstitucional();
      if (errTelefono) errores.push(errTelefono);

      const errCalle = validarCampoRequerido(
        document.getElementById('calle'),
        'La calle es obligatoria (ej: Av. Medrano)'
      );
      if (errCalle) errores.push(errCalle);

      const errAltura = validarCampoRequerido(
        document.getElementById('altura'),
        'La altura es obligatoria (ej: 951)',
        (val) => (Number(val) <= 0 || Number.isNaN(Number(val)) ? 'La altura debe ser un número positivo mayor a 0' : null)
      );
      if (errAltura) errores.push(errAltura);

      const errCiudad = validarCampoRequerido(
        document.getElementById('ciudad'),
        'La localidad o ciudad es obligatoria (ej: Almagro / CABA)'
      );
      if (errCiudad) errores.push(errCiudad);

      const errProvincia = validarCampoRequerido(
        document.getElementById('provincia'),
        'La provincia es obligatoria (ej: Buenos Aires)'
      );
      if (errProvincia) errores.push(errProvincia);

      const errPais = validarCampoRequerido(
        document.getElementById('pais'),
        'El país es obligatorio (ej: Argentina)'
      );
      if (errPais) errores.push(errPais);

      const errRepNombre = validarCampoRequerido(
        document.getElementById('representanteNombre'),
        'El nombre del referente es obligatorio (ej: Juan)'
      );
      if (errRepNombre) errores.push(errRepNombre);

      const errRepApellido = validarCampoRequerido(
        document.getElementById('representanteApellido'),
        'El apellido del referente es obligatorio (ej: Pérez)'
      );
      if (errRepApellido) errores.push(errRepApellido);

      const errContacto = validarMedioContacto();
      if (errContacto) errores.push(errContacto);

      const errUsuario = validarCampoRequerido(
        usernameInput,
        'El nombre de usuario institucional es obligatorio (ej: comedor_sol)',
        (val) => (val.length < 3 ? 'El nombre de usuario debe tener entre 3 y 50 caracteres' : null)
      );
      if (errUsuario) errores.push(errUsuario);

      const errTerminos = validarCampoRequerido(
        document.getElementById('aceptoTerminos') || form.querySelector('input[name="aceptoTerminos"]'),
        'Debés aceptar los términos y condiciones de participación para continuar'
      );
      if (errTerminos) errores.push(errTerminos);

      if (errores.length > 0) {
        e.preventDefault();
        mostrarToastErrores(errores);
        const primerInvalido = form.querySelector('.is-invalid');
        if (primerInvalido) {
          primerInvalido.focus();
        }
        return;
      }

      // Activar spinner visual en el botón de submit durante el despacho válido
      submitBtn.classList.add('btn-loading');
      const textSpan = submitBtn.querySelector('.btn-text');
      const spinner = submitBtn.querySelector('.btn-spinner');

      if (textSpan) textSpan.textContent = 'Registrando entidad...';
      if (spinner) spinner.classList.remove('is-hidden');
    });

    // Limpiar clases de error reactivamente al editar
    form.querySelectorAll('input, select').forEach((el) => {
      const eventType = el.type === 'checkbox' || el.tagName === 'SELECT' ? 'change' : 'input';
      el.addEventListener(eventType, () => {
        limpiarErrorCampo(el);
      });
    });
  }
});
