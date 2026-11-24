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

  document.addEventListener('click', event => {
    const photoTrigger = event.target.closest('[data-photo-trigger]');
    if (photoTrigger) {
      event.preventDefault();
      modalOpener = photoTrigger;
      const modalFoto = document.getElementById('modal-cargar-foto');
      const esCambio = photoTrigger.textContent.trim().toLowerCase().startsWith('cambiar');
      const tituloModal = document.getElementById('titulo-cargar-foto');
      const botonGuardar = document.getElementById('boton-guardar-foto');
      const formFoto = document.getElementById('form-cargar-foto');
      if (tituloModal) {
        tituloModal.textContent = esCambio ? 'Cambiar foto de la donación' : 'Cargar foto de la donación';
      }
      if (botonGuardar) {
        botonGuardar.textContent = esCambio ? 'Cambiar foto' : 'Cargar foto';
      }
      const etiquetaDonacion = photoTrigger.dataset.donationLabel || 'esta donación';
      document.getElementById('detalle-donacion-foto').textContent = photoTrigger.dataset.donationLabel
        ? `Donación (${etiquetaDonacion}). Seleccioná una imagen JPG, PNG o WebP de hasta 5 MB.`
        : 'Seleccioná una imagen JPG, PNG o WebP de hasta 5 MB.';
      document.getElementById('archivo-foto-donacion').value = '';
      document.getElementById('nombre-archivo-foto').textContent = 'JPG, PNG o WebP, máximo 5 MB';
      formFoto.dataset.donationId = photoTrigger.dataset.donationId;
      formFoto.dataset.donationLabel = photoTrigger.dataset.donationLabel || '';
      formFoto.dataset.esCambio = esCambio ? 'true' : 'false';
      document.getElementById('foto-feedback').textContent = '';
      document.getElementById('foto-feedback').hidden = true;
      UICore.abrirModal(modalFoto, photoTrigger);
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

      const etiquetaEntrega = failedTrigger.dataset.deliveryLabel;
      document.getElementById('detalle-entrega-fallida').textContent = etiquetaEntrega
        ? `Entrega en ${etiquetaEntrega}. Indicá el motivo por el cual no la recibiste; todas sus donaciones van a pasar a entrega fallida.`
        : 'Indicá el motivo por el cual no recibiste esta entrega; todas sus donaciones van a pasar a entrega fallida.';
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

    const mostrarErrorFoto = mensaje => {
      feedback.hidden = false;
      feedback.setAttribute('role', 'alert');
      feedback.textContent = mensaje;
    };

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
        mostrarErrorFoto(resultado.mensaje || 'No se pudo guardar la foto. Verificá que la donación esté entregada.');
        return;
      }

      const esCambio = form.dataset.esCambio === 'true';
      const modalFoto = document.getElementById('modal-cargar-foto');
      const mensajeExito = resultado.mensaje || (
        esCambio
          ? 'La foto de la donación se actualizó correctamente.'
          : 'La foto de la donación se cargó correctamente.'
      );

      feedback.hidden = true;
      feedback.textContent = '';
      inputArchivo.value = '';
      document.getElementById('nombre-archivo-foto').textContent = 'JPG, PNG o WebP, máximo 5 MB';
      const etiquetaDonacion = form.dataset.donationLabel || 'Donación recibida';
      if (modalOpener) {
        modalOpener.textContent = 'Cambiar foto';
        modalOpener.setAttribute('aria-label', `Cambiar foto de ${etiquetaDonacion}`);
      }
      if (resultado.urlFoto) {
        const filaDonacion = document.querySelector(`tr[data-donation-id="${CSS.escape(String(donationId))}"]`);
        const accionCelda = filaDonacion?.querySelector('[data-donation-action]');
        const accionesWrap = accionCelda?.querySelector('.table-actions') || accionCelda;
        if (accionesWrap) {
          let btnVerFoto = accionesWrap.querySelector('.btn-ver-foto');
          if (!btnVerFoto) {
            btnVerFoto = UICore.crearBotonVerFoto({
              url: resultado.urlFoto,
              titulo: 'Foto de entrega recibida',
              subtitulo: etiquetaDonacion,
              ariaLabel: `Ver foto de ${etiquetaDonacion}`
            });
            const placeholder = accionesWrap.querySelector('.btn-ver-foto-placeholder');
            if (placeholder) {
              placeholder.replaceWith(btnVerFoto);
            } else {
              accionesWrap.prepend(btnVerFoto);
            }
          } else {
            btnVerFoto.setAttribute('data-foto-preview', resultado.urlFoto);
            btnVerFoto.setAttribute('data-foto-titulo', 'Foto de entrega recibida');
            btnVerFoto.setAttribute('data-foto-subtitulo', etiquetaDonacion);
          }
        }
      }
      UICore.cerrarModal(modalFoto);
      UICore.mostrarToast(
        esCambio ? 'Foto actualizada' : 'Foto cargada',
        mensajeExito,
        'success'
      );
    } catch (error) {
      mostrarErrorFoto(error.message || 'No pudimos conectarnos para guardar la foto. Probá de nuevo.');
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
    if (!boton || boton.disabled) return;
    const filaEntrega = form.closest('tr');
    const accionEntrega = filaEntrega.querySelector('[data-delivery-action]');
    const textoOriginal = boton.textContent.trim();
    accionEntrega.querySelector('[data-delivery-error]')?.remove();
    boton.disabled = true;
    boton.classList.add('btn-confirmando');
    boton.textContent = 'Confirmando…';

    const mostrarErrorConfirmacion = mensaje => {
      boton.disabled = false;
      boton.classList.remove('btn-confirmando');
      boton.textContent = textoOriginal;
      const errorEntrega = document.createElement('span');
      errorEntrega.className = 'sin-ruta dashboard-error';
      errorEntrega.setAttribute('role', 'alert');
      errorEntrega.dataset.deliveryError = '';
      errorEntrega.textContent = mensaje;
      accionEntrega.append(errorEntrega);
    };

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
        mostrarErrorConfirmacion(resultado.mensaje || 'No se pudo confirmar la recepción.');
        return;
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
          const btnVerFotoExistente = accionDonacion.querySelector('.btn-ver-foto');
          const accionesWrap = document.createElement('div');
          accionesWrap.className = 'table-actions';
          if (btnVerFotoExistente) {
            accionesWrap.appendChild(btnVerFotoExistente);
          } else {
            const placeholder = document.createElement('span');
            placeholder.className = 'btn-ver-foto-placeholder';
            placeholder.setAttribute('aria-hidden', 'true');
            accionesWrap.appendChild(placeholder);
          }
          const etiquetaDonacion = filaDonacion.dataset.donationLabel || 'esta donación';
          const botonFoto = document.createElement('a');
          botonFoto.href = '#modal-cargar-foto';
          botonFoto.className = 'btn btn-confirmar';
          botonFoto.dataset.photoTrigger = '';
          botonFoto.dataset.donationId = String(id);
          if (filaDonacion.dataset.donationLabel) {
            botonFoto.dataset.donationLabel = filaDonacion.dataset.donationLabel;
          }
          botonFoto.setAttribute('aria-label', `Cargar foto de ${etiquetaDonacion}`);
          botonFoto.textContent = 'Cargar foto';
          accionesWrap.appendChild(botonFoto);
          accionDonacion.replaceChildren(accionesWrap);
        }
      });
    } catch (error) {
      mostrarErrorConfirmacion(error.message || 'No se pudo confirmar la recepción.');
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

    const mostrarErrorFallida = mensaje => {
      feedback.hidden = false;
      feedback.setAttribute('role', 'alert');
      feedback.textContent = mensaje;
    };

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
        mostrarErrorFallida(resultado.mensaje || 'No se pudo informar la entrega como no recibida.');
        return;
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
      mostrarErrorFallida(error.message || 'No se pudo informar la entrega como no recibida.');
    } finally {
      boton.disabled = false;
      boton.textContent = textoOriginal;
    }
  });