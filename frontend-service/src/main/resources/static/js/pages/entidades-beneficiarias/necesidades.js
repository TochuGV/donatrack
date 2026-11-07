import { UICore } from '../../core/ui-core.js';

function abrirModalNecesidad() {
  const modal = document.getElementById('modal-nueva-necesidad');
  if (modal) {
    if (window.UICore && typeof window.UICore.abrirModal === 'function') {
      window.UICore.abrirModal(modal);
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
    if (window.UICore && typeof window.UICore.cerrarModal === 'function') {
      window.UICore.cerrarModal(modal);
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
  const btn = document.getElementById('btn-registrar-necesidad');
  if (btn) {
    btn.addEventListener('click', abrirModalNecesidad);
  }

  const tipoSelect = document.getElementById('nec-tipo');
  if (tipoSelect) {
    tipoSelect.addEventListener('change', togglePeriodo);
  }

  const catSelect = document.getElementById('nec-categoria');
  const subcatSelect = document.getElementById('nec-subcategoria');

  if (catSelect) {
    catSelect.addEventListener('change', () => {
      actualizarEstadoSubcategoria();
    });
  }

  if (subcatSelect) {
    subcatSelect.addEventListener('htmx:afterSwap', () => {
      actualizarEstadoSubcategoria();
    });
  }

  actualizarEstadoSubcategoria();
  togglePeriodo();
});
