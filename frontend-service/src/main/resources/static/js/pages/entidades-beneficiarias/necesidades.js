import { UICore } from '../../core/ui-core.js';

const MENSAJE_OBLIGATORIO = 'Este campo es obligatorio';

function obtenerFormulario() {
  return document.getElementById('form-nueva-necesidad');
}

function esClickEnCierreModal(relatedTarget) {
  if (!relatedTarget || typeof relatedTarget.closest !== 'function') return false;
  return Boolean(relatedTarget.closest('[data-dismiss="modal"], .modal-close, [data-modal-close]'));
}

function marcarErrorCampo(control, mensaje) {
  if (!control) return;
  control.classList.add('is-invalid');
  control.setAttribute('aria-invalid', 'true');

  const group = control.closest('.form-group');
  if (!group) return;

  let feedback = group.querySelector('.invalid-feedback');
  if (!feedback) {
    feedback = document.createElement('span');
    feedback.className = 'invalid-feedback';
    feedback.setAttribute('role', 'alert');
    group.appendChild(feedback);
  }
  if (!feedback.id && control.id) {
    feedback.id = `${control.id}-error`;
  }
  feedback.textContent = mensaje;
  feedback.classList.remove('is-hidden');
  if (feedback.id) {
    control.setAttribute('aria-describedby', feedback.id);
  }
}

function limpiarErrorCampo(control) {
  if (!control) return;
  control.classList.remove('is-invalid');
  control.removeAttribute('aria-invalid');
  control.removeAttribute('aria-describedby');

  const group = control.closest('.form-group');
  const feedback = group ? group.querySelector('.invalid-feedback') : null;
  if (feedback) {
    feedback.textContent = '';
    feedback.classList.add('is-hidden');
  }
}

function limpiarErroresFormulario(form) {
  if (!form) return;
  form.querySelectorAll('.is-invalid').forEach(limpiarErrorCampo);
  form.querySelectorAll('.invalid-feedback').forEach(span => {
    span.textContent = '';
    span.classList.add('is-hidden');
  });
}

function validarCategoria() {
  const catSelect = document.getElementById('nec-categoria');
  if (!catSelect) return true;
  if (!catSelect.value || catSelect.value.trim() === '') {
    marcarErrorCampo(catSelect, MENSAJE_OBLIGATORIO);
    return false;
  }
  limpiarErrorCampo(catSelect);
  return true;
}

function validarSubcategoria({ permitirDeshabilitado = false } = {}) {
  const subcatSelect = document.getElementById('nec-subcategoria');
  if (!subcatSelect) return true;
  if (subcatSelect.disabled && !permitirDeshabilitado) {
    limpiarErrorCampo(subcatSelect);
    return true;
  }
  if (!subcatSelect.value || subcatSelect.value.trim() === '') {
    marcarErrorCampo(subcatSelect, MENSAJE_OBLIGATORIO);
    return false;
  }
  limpiarErrorCampo(subcatSelect);
  return true;
}

function validarDescripcion() {
  const descInput = document.getElementById('nec-descripcion');
  if (!descInput) return true;
  if (!descInput.value || descInput.value.trim() === '') {
    marcarErrorCampo(descInput, MENSAJE_OBLIGATORIO);
    return false;
  }
  limpiarErrorCampo(descInput);
  return true;
}

function validarObjetivo() {
  const objetivoInput = document.getElementById('nec-objetivo');
  if (!objetivoInput) return true;
  const valor = (objetivoInput.value || '').trim();
  if (!valor) {
    marcarErrorCampo(objetivoInput, MENSAJE_OBLIGATORIO);
    return false;
  }
  const numero = Number(valor);
  if (!Number.isInteger(numero) || numero < 1) {
    marcarErrorCampo(objetivoInput, 'Ingresá una cantidad mayor o igual a 1');
    return false;
  }
  limpiarErrorCampo(objetivoInput);
  return true;
}

function validarPeriodo() {
  const tipoSelect = document.getElementById('nec-tipo');
  const selectPeriodo = document.getElementById('nec-periodo');
  if (!tipoSelect || !selectPeriodo) return true;
  if (tipoSelect.value !== 'PERIODICA' || selectPeriodo.disabled) {
    limpiarErrorCampo(selectPeriodo);
    return true;
  }
  if (!selectPeriodo.value || selectPeriodo.value.trim() === '') {
    marcarErrorCampo(selectPeriodo, MENSAJE_OBLIGATORIO);
    return false;
  }
  limpiarErrorCampo(selectPeriodo);
  return true;
}

function validarFormulario() {
  const catOk = validarCategoria();
  const subcatOk = validarSubcategoria({ permitirDeshabilitado: !catOk });
  const descOk = validarDescripcion();
  const objOk = validarObjetivo();
  const perOk = validarPeriodo();
  return catOk && subcatOk && descOk && objOk && perOk;
}

function abrirModalNecesidad({ limpiarErrores = false } = {}) {
  const modal = document.getElementById('modal-nueva-necesidad');
  if (modal) {
    if (limpiarErrores) {
      limpiarErroresFormulario(obtenerFormulario());
    }
    if (window.UICore && typeof window.UICore.abrirModal === 'function') {
      window.UICore.abrirModal(modal);
    } else if (UICore && typeof UICore.abrirModal === 'function') {
      UICore.abrirModal(modal);
    } else {
      modal.classList.add('is-active');
    }
    actualizarEstadoSubcategoria();
    togglePeriodo();
  }
}

function cerrarModalNecesidad() {
  const modal = document.getElementById('modal-nueva-necesidad');
  if (modal) {
    limpiarErroresFormulario(obtenerFormulario());
    if (window.UICore && typeof window.UICore.cerrarModal === 'function') {
      window.UICore.cerrarModal(modal);
    } else if (UICore && typeof UICore.cerrarModal === 'function') {
      UICore.cerrarModal(modal);
    } else {
      modal.classList.remove('is-active');
    }
  }
}

function togglePeriodo() {
  const tipoSelect = document.getElementById('nec-tipo');
  const selectPeriodo = document.getElementById('nec-periodo');
  if (!tipoSelect || !selectPeriodo) return;

  const optNoAplica = document.getElementById('opt-periodo-no-aplica') || selectPeriodo.querySelector('option[value=""]');

  if (tipoSelect.value === 'PERIODICA') {
    selectPeriodo.disabled = false;
    selectPeriodo.required = true;
    selectPeriodo.setAttribute('aria-required', 'true');
    if (optNoAplica) {
      optNoAplica.hidden = true;
      optNoAplica.disabled = true;
    }
    if (!selectPeriodo.value) {
      selectPeriodo.value = 'MENSUAL';
    }
  } else {
    if (optNoAplica) {
      optNoAplica.hidden = false;
      optNoAplica.disabled = false;
    }
    selectPeriodo.value = '';
    selectPeriodo.disabled = true;
    selectPeriodo.required = false;
    selectPeriodo.removeAttribute('aria-required');
    limpiarErrorCampo(selectPeriodo);
  }
}

function actualizarEstadoSubcategoria() {
  const catSelect = document.getElementById('nec-categoria');
  const subcatSelect = document.getElementById('nec-subcategoria');
  if (!catSelect || !subcatSelect) return;

  const tieneCategoria = Boolean(catSelect.value && catSelect.value.trim() !== '');
  subcatSelect.disabled = !tieneCategoria;

  if (!tieneCategoria) {
    subcatSelect.value = '';
    if (subcatSelect.options.length <= 1) {
      subcatSelect.innerHTML = '<option value="">Seleccione una categoría primero</option>';
    }
  }
}

window.abrirModalNecesidad = abrirModalNecesidad;
window.cerrarModalNecesidad = cerrarModalNecesidad;
window.togglePeriodo = togglePeriodo;
window.actualizarEstadoSubcategoria = actualizarEstadoSubcategoria;

export { abrirModalNecesidad, cerrarModalNecesidad, togglePeriodo, actualizarEstadoSubcategoria };

document.addEventListener('DOMContentLoaded', () => {
  const modal = document.getElementById('modal-nueva-necesidad');
  const form = obtenerFormulario();
  const btn = document.getElementById('btn-registrar-necesidad');
  const tipoSelect = document.getElementById('nec-tipo');
  const catSelect = document.getElementById('nec-categoria');
  const subcatSelect = document.getElementById('nec-subcategoria');
  const descInput = document.getElementById('nec-descripcion');
  const objetivoInput = document.getElementById('nec-objetivo');
  const periodoSelect = document.getElementById('nec-periodo');

  if (btn) {
    btn.addEventListener('click', () => abrirModalNecesidad({ limpiarErrores: true }));
  }

  if (modal) {
    modal.querySelectorAll('[data-dismiss="modal"], .modal-close').forEach(closeBtn => {
      closeBtn.addEventListener('click', () => limpiarErroresFormulario(form));
    });
    const observer = new MutationObserver(() => {
      if (modal.classList.contains('is-closed')) {
        limpiarErroresFormulario(form);
      }
    });
    observer.observe(modal, { attributes: true, attributeFilter: ['class'] });
  }

  function vincularBlur(control, validador) {
    if (!control) return;
    control.addEventListener('blur', (e) => {
      if (esClickEnCierreModal(e.relatedTarget)) return;
      validador();
    });
  }

  vincularBlur(catSelect, validarCategoria);
  vincularBlur(subcatSelect, () => validarSubcategoria());
  vincularBlur(descInput, validarDescripcion);
  vincularBlur(objetivoInput, validarObjetivo);
  vincularBlur(periodoSelect, validarPeriodo);

  if (tipoSelect) {
    tipoSelect.addEventListener('change', togglePeriodo);
  }

  if (catSelect) {
    catSelect.addEventListener('change', () => {
      actualizarEstadoSubcategoria();
      if (catSelect.value && catSelect.value.trim() !== '') {
        limpiarErrorCampo(catSelect);
      } else if (catSelect.classList.contains('is-invalid')) {
        validarCategoria();
      }
      if (subcatSelect) {
        limpiarErrorCampo(subcatSelect);
      }
    });
  }

  if (subcatSelect) {
    subcatSelect.addEventListener('change', () => {
      if (subcatSelect.classList.contains('is-invalid')) {
        validarSubcategoria();
      }
    });
    subcatSelect.addEventListener('htmx:afterSwap', () => {
      actualizarEstadoSubcategoria();
    });
  }

  if (descInput) {
    descInput.addEventListener('input', () => {
      if (descInput.classList.contains('is-invalid')) {
        validarDescripcion();
      }
    });
  }

  if (objetivoInput) {
    objetivoInput.addEventListener('input', () => {
      if (objetivoInput.classList.contains('is-invalid')) {
        validarObjetivo();
      }
    });
  }

  if (periodoSelect) {
    periodoSelect.addEventListener('change', () => {
      if (periodoSelect.classList.contains('is-invalid')) {
        validarPeriodo();
      }
    });
  }

  if (form) {
    form.addEventListener('submit', (e) => {
      if (!validarFormulario()) {
        e.preventDefault();
        const primerInvalido = form.querySelector('.is-invalid:not(:disabled)');
        if (primerInvalido && typeof primerInvalido.focus === 'function') {
          primerInvalido.focus();
        }
      }
    });
  }

  actualizarEstadoSubcategoria();
  togglePeriodo();
});
