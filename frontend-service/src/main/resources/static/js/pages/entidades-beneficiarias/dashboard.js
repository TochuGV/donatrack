import { UICore } from '../../core/ui-core.js';

// Script intacto, maneja la carga de la foto y el confirm de entrega.
  /*const categoriaSelect = document.getElementById('filter-categoria');
  const subcategoriaSelect = document.getElementById('filter-subcategoria');
  const subcategoriasFeedback = document.getElementById('subcategorias-feedback');
  let solicitudSubcategorias = 0;

  categoriaSelect?.addEventListener('change', async () => {
    const categoriaId = categoriaSelect.value;
    const solicitudActual = ++solicitudSubcategorias;
    subcategoriaSelect.replaceChildren(new Option(categoriaId ? 'Cargando subcategorías…' : 'Todas', ''));
    subcategoriaSelect.disabled = true;
    subcategoriasFeedback.textContent = categoriaId ? 'Cargando subcategorías.' : '';
    if (!categoriaId) return;

    try {
      const respuesta = await fetch(`/entidades-beneficiarias/subcategorias?categoriaId=${encodeURIComponent(categoriaId)}`, { headers: { 'Accept': 'application/json' } });
      if (!respuesta.ok) throw new Error('No se pudieron cargar las subcategorías.');
      const subcategorias = await respuesta.json();
      if (solicitudActual !== solicitudSubcategorias) return;

      subcategoriaSelect.replaceChildren(new Option('Todas', ''));
      subcategorias.forEach(subcategoria => { subcategoriaSelect.add(new Option(subcategoria.nombre, subcategoria.id)); });
      subcategoriaSelect.disabled = false;
      subcategoriasFeedback.textContent = `${subcategorias.length} subcategorías disponibles.`;
    } catch (error) {
      if (solicitudActual !== solicitudSubcategorias) return;
      subcategoriaSelect.replaceChildren(new Option('No se pudieron cargar', ''));
      subcategoriasFeedback.textContent = error.message;
    }
  });*/

  let modalOpener = null;
  function modalActivo() { return document.querySelector('.modal:target'); }
  function enfocarModal() { const modal = modalActivo(); if (modal) modal.querySelector('.modal-close')?.focus(); }

  document.addEventListener('click', event => {
    const photoTrigger = event.target.closest('[data-photo-trigger]');
    if (photoTrigger) {
      modalOpener = photoTrigger;
      document.getElementById('detalle-donacion-foto').textContent = `Donación #${photoTrigger.dataset.donationId}. Seleccioná una imagen JPG, PNG o WebP de hasta 5 MB.`;
      document.getElementById('archivo-foto-donacion').value = '';
      document.getElementById('nombre-archivo-foto').textContent = 'JPG, PNG o WebP, máximo 5 MB';
      document.getElementById('form-cargar-foto').dataset.donationId = photoTrigger.dataset.donationId;
      document.getElementById('foto-feedback').textContent = '';
      document.getElementById('foto-feedback').hidden = true;
      window.setTimeout(enfocarModal, 0);
      return;
    }

    const failedTrigger = event.target.closest('[data-failed-delivery-trigger]');
    if (failedTrigger) {
      event.preventDefault();
      modalOpener = failedTrigger;
      const modalFallida = document.getElementById('modal-entrega-fallida');
      const formFallida = document.getElementById('form-entrega-fallida');
      const motivoInput = document.getElementById('motivo-entrega-fallida');
      const feedback = document.getElementById('entrega-fallida-feedback');
      const boton = document.getElementById('boton-confirmar-fallida');

      document.getElementById('detalle-entrega-fallida').textContent =
        `Entrega #${failedTrigger.dataset.deliveryId}. Indicá el motivo por el cual no la recibiste; todas sus donaciones pasarán a entrega fallida.`;
      formFallida.dataset.deliveryId = failedTrigger.dataset.deliveryId;
      formFallida.dataset.actionUrl = failedTrigger.dataset.actionUrl;
      motivoInput.value = '';
      feedback.textContent = '';
      feedback.hidden = true;
      boton.disabled = false;
      boton.textContent = 'Confirmar entrega no recibida';
      UICore.abrirModal(modalFallida, failedTrigger);
      window.setTimeout(() => motivoInput.focus(), 60);
    }
  });

  document.getElementById('archivo-foto-donacion').addEventListener('change', event => {
    const archivo = event.currentTarget.files[0];
    if (archivo) document.getElementById('nombre-archivo-foto').textContent = archivo.name;
  });

  document.addEventListener('keydown', event => {
    const modal = modalActivo();
    if (!modal) return;
    if (event.key === 'Escape') {
      event.preventDefault(); window.location.hash = 'contenido-principal';
      window.setTimeout(() => modalOpener?.focus(), 0); return;
    }
    if (event.key === 'Tab') {
      const elementos = Array.from(modal.querySelectorAll('a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled])'));
      const primero = elementos[0];
      const ultimo = elementos[elementos.length - 1];
      if (event.shiftKey && document.activeElement === primero) {
        event.preventDefault(); ultimo.focus();
      } else if (!event.shiftKey && document.activeElement === ultimo) {
        event.preventDefault(); primero.focus();
      }
    }
  });

  document.querySelectorAll('.modal-close').forEach(cierre => {
    cierre.addEventListener('click', () => window.setTimeout(() => modalOpener?.focus(), 0));
  });

  window.addEventListener('hashchange', () => {
    if (modalActivo()) window.setTimeout(enfocarModal, 0); else window.setTimeout(() => modalOpener?.focus(), 0);
  });

  document.getElementById('form-cargar-foto').addEventListener('submit', async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const donationId = form.dataset.donationId;
    const feedback = document.getElementById('foto-feedback');
    const inputArchivo = document.getElementById('archivo-foto-donacion');
    const botonGuardar = document.getElementById('boton-guardar-foto');
    const archivo = inputArchivo.files[0];
    const tipoValido = archivo && (
      ['image/jpeg', 'image/png', 'image/webp'].includes(archivo.type) ||
      (archivo.type === '' && /\.(jpe?g|png|webp)$/i.test(archivo.name))
    );

    if (!archivo || !tipoValido || archivo.size > 5 * 1024 * 1024) {
      feedback.hidden = false;
      feedback.setAttribute('role', 'alert');
      feedback.textContent = 'Seleccioná una imagen JPG, PNG o WebP de hasta 5 MB.';
      inputArchivo.focus();
      return;
    }

    const textoOriginal = botonGuardar ? botonGuardar.textContent.trim() : 'Cargar foto';
    if (botonGuardar) {
      botonGuardar.disabled = true;
      botonGuardar.textContent = 'Guardando foto…';
    }
    feedback.hidden = true;
    feedback.textContent = '';

    try {
      const formData = new FormData();
      formData.append('foto', archivo);

      const csrfToken = document.querySelector('meta[name="_csrf"]')?.content
        || form.querySelector('input[name="_csrf"]')?.value;
      const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content || 'X-CSRF-TOKEN';
      const headers = { 'Accept': 'application/json' };
      if (csrfToken) headers[csrfHeader] = csrfToken;

      const respuesta = await fetch(`/entidades-beneficiarias/donaciones/${encodeURIComponent(donationId)}/foto`, {
        method: 'POST',
        headers,
        body: formData
      });
      const resultado = await respuesta.json().catch(() => ({}));
      if (!respuesta.ok) {
        throw new Error(resultado.mensaje || 'No se pudo guardar la foto. Verificá que la donación esté entregada.');
      }

      feedback.hidden = false;
      feedback.setAttribute('role', 'status');
      feedback.textContent = resultado.mensaje || 'La foto de la donación se guardó correctamente.';
      inputArchivo.value = '';
      document.getElementById('nombre-archivo-foto').textContent = 'JPG, PNG o WebP, máximo 5 MB';
      if (modalOpener) {
        modalOpener.textContent = 'Cambiar foto';
      }
    } catch (error) {
      feedback.hidden = false;
      feedback.setAttribute('role', 'alert');
      feedback.textContent = error.message;
    } finally {
      if (botonGuardar) {
        botonGuardar.disabled = false;
        botonGuardar.textContent = textoOriginal;
      }
    }
  });

  document.addEventListener('submit', async event => {
    const form = event.target.closest('[data-delivery-form]');
    if (!form) return;
    event.preventDefault();

    const boton = form.querySelector('button[type="submit"]');
    const filaEntrega = form.closest('tr');
    const accionEntrega = filaEntrega.querySelector('[data-delivery-action]');
    const textoOriginal = boton.textContent.trim();
    accionEntrega.querySelector('[data-delivery-error]')?.remove();
    boton.disabled = true;
    boton.classList.add('btn-confirmando');
    boton.textContent = 'Confirmando…';

    try {
      const csrfToken = document.querySelector('meta[name="_csrf"]')?.content
        || form.querySelector('input[name="_csrf"]')?.value;
      const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content || 'X-CSRF-TOKEN';
      const headers = { 'Accept': 'application/json' };
      if (csrfToken) headers[csrfHeader] = csrfToken;

      const respuesta = await fetch(form.action, {
        method: form.method.toUpperCase(),
        headers
      });
      const contentType = respuesta.headers.get('content-type') || '';
      const esJson = contentType.includes('application/json');
      const resultado = esJson ? await respuesta.json().catch(() => ({})) : {};
      if (!respuesta.ok || respuesta.redirected || !esJson) {
        throw new Error(resultado.mensaje || 'No se pudo confirmar la recepción.');
      }

      const estadoEntrega = filaEntrega.querySelector('[data-delivery-state]');
      if (estadoEntrega) {
        const badge = document.createElement('span');
        badge.className = 'badge badge-success';
        badge.textContent = 'Entregada';
        estadoEntrega.replaceChildren(badge);
        estadoEntrega.dataset.state = 'ENTREGADA';
      }
      if (accionEntrega) {
        const confirmada = document.createElement('span');
        confirmada.className = 'sin-ruta';
        confirmada.textContent = 'Recepción confirmada';
        confirmada.setAttribute('role', 'status');
        accionEntrega.replaceChildren(confirmada);
      }

      (resultado.donacionIds || []).forEach(id => {
        const filaDonacion = document.querySelector(`tr[data-donation-id="${id}"]`);
        if (!filaDonacion) return;
        const estadoDonacion = filaDonacion.querySelector('[data-donation-state]');
        if (estadoDonacion) {
          const badge = document.createElement('span');
          badge.className = 'badge badge-success';
          badge.textContent = 'Entregada';
          estadoDonacion.replaceChildren(badge);
        }
        const accionDonacion = filaDonacion.querySelector('[data-donation-action]');
        if (accionDonacion) {
          const botonFoto = document.createElement('a');
          botonFoto.href = '#modal-cargar-foto';
          botonFoto.className = 'btn btn-confirmar';
          botonFoto.dataset.photoTrigger = '';
          botonFoto.dataset.donationId = String(id);
          botonFoto.setAttribute('aria-label', `Cargar foto de la donación ${id}`);
          botonFoto.textContent = 'Cargar foto';
          accionDonacion.replaceChildren(botonFoto);
        }
      });
    } catch (error) {
      boton.disabled = false;
      boton.classList.remove('btn-confirmando');
      boton.textContent = textoOriginal;
      const errorEntrega = document.createElement('span');
      errorEntrega.className = 'sin-ruta dashboard-error';
      errorEntrega.setAttribute('role', 'alert');
      errorEntrega.dataset.deliveryError = '';
      errorEntrega.textContent = error.message;
      accionEntrega.append(errorEntrega);
    }
  });

  document.getElementById('form-entrega-fallida')?.addEventListener('submit', async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const deliveryId = form.dataset.deliveryId;
    const actionUrl = form.dataset.actionUrl;
    const motivoInput = document.getElementById('motivo-entrega-fallida');
    const feedback = document.getElementById('entrega-fallida-feedback');
    const boton = document.getElementById('boton-confirmar-fallida');

    const motivo = (motivoInput.value || '').trim();
    if (!motivo) {
      feedback.hidden = false;
      feedback.textContent = 'Ingresá un motivo para informar la entrega como no recibida.';
      motivoInput.focus();
      return;
    }

    feedback.hidden = true;
    feedback.textContent = '';
    const textoOriginal = boton.textContent.trim();
    boton.disabled = true;
    boton.textContent = 'Informando…';

    try {
      const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
      const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content || 'X-CSRF-TOKEN';
      const headers = {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      };
      if (csrfToken) headers[csrfHeader] = csrfToken;

      const respuesta = await fetch(actionUrl, {
        method: 'POST',
        headers,
        body: JSON.stringify({ motivo })
      });
      const contentType = respuesta.headers.get('content-type') || '';
      const esJson = contentType.includes('application/json');
      const resultado = esJson ? await respuesta.json().catch(() => ({})) : {};
      if (!respuesta.ok || respuesta.redirected || !esJson) {
        throw new Error(resultado.mensaje || 'No se pudo informar la entrega como no recibida.');
      }

      const filaEntrega = document.querySelector(`tr[data-delivery-id="${CSS.escape(deliveryId)}"]`);
      if (filaEntrega) {
        const estadoEntrega = filaEntrega.querySelector('[data-delivery-state]');
        if (estadoEntrega) {
          const badge = document.createElement('span');
          badge.className = 'badge badge-warning';
          badge.textContent = 'No recibida';
          estadoEntrega.replaceChildren(badge);
          estadoEntrega.dataset.state = 'NO_RECIBIDA';
        }
        const accionEntrega = filaEntrega.querySelector('[data-delivery-action]');
        if (accionEntrega) {
          const informada = document.createElement('span');
          informada.className = 'sin-ruta';
          informada.textContent = 'Informada como no recibida';
          informada.setAttribute('role', 'status');
          accionEntrega.replaceChildren(informada);
        }
      }

      (resultado.donacionIds || []).forEach(id => {
        const filaDonacion = document.querySelector(`tr[data-donation-id="${id}"]`);
        if (!filaDonacion) return;
        const estadoDonacion = filaDonacion.querySelector('[data-donation-state]');
        if (estadoDonacion) {
          const badge = document.createElement('span');
          badge.className = 'badge badge-danger';
          badge.textContent = 'Entrega fallida';
          estadoDonacion.replaceChildren(badge);
        }
        const accionDonacion = filaDonacion.querySelector('[data-donation-action]');
        if (accionDonacion) {
          const sinAccion = document.createElement('span');
          sinAccion.className = 'sin-ruta';
          sinAccion.textContent = '—';
          accionDonacion.replaceChildren(sinAccion);
        }
      });

      const modalFallida = document.getElementById('modal-entrega-fallida');
      UICore.cerrarModal(modalFallida);
    } catch (error) {
      feedback.hidden = false;
      feedback.textContent = error.message;
    } finally {
      boton.disabled = false;
      boton.textContent = textoOriginal;
    }
  });