// --- LÓGICA DE REINDEXACIÓN (Mapeo automático de nombres para el POST nativo) ---
function reindexarContactos(containerId, isHumana) {
  const container = document.getElementById(containerId);
  if (!container) return;
  const filas = container.querySelectorAll('[data-contact-row]');

  filas.forEach((fila, index) => {
    fila.querySelector('[data-contact-type]').name = `contactos[${index}].tipo`;
    fila.querySelector('[data-contact-value]').name = `contactos[${index}].valor`;
    if (isHumana) {
      const hiddenPref = fila.querySelector('[data-hidden-preferred]');
      if (hiddenPref) hiddenPref.name = `contactos[${index}].esPreferido`;
    }
  });
}

function reindexarRepresentantes() {
  const bloques = document.querySelectorAll('[data-representante]');
  const sinRepresentantes = document.getElementById('sin-representantes');
  if (sinRepresentantes) sinRepresentantes.hidden = bloques.length !== 0;

  bloques.forEach((bloque, index) => {
    const num = bloque.querySelector('[data-rep-number]');
    if (num) num.textContent = String(index + 1);

    const idInput = bloque.querySelector('[data-rep-id]');
    if (idInput) idInput.name = `representantes[${index}].id`;

    const nombreInput = bloque.querySelector('[data-rep-nombre]');
    if (nombreInput) nombreInput.name = `representantes[${index}].nombre`;

    const apellidoInput = bloque.querySelector('[data-rep-apellido]');
    if (apellidoInput) apellidoInput.name = `representantes[${index}].apellido`;

    const tipoInput = bloque.querySelector('[data-rep-contact-type]');
    if (tipoInput) tipoInput.name = `representantes[${index}].medioDeContacto.tipo`;

    const valorInput = bloque.querySelector('[data-rep-contact-value]');
    if (valorInput) valorInput.name = `representantes[${index}].medioDeContacto.valor`;
  });
}

// --- AGREGAR ELEMENTOS ---
function agregarContacto(containerId, isHumana) {
  const container = document.getElementById(containerId);
  const original = container.querySelector('[data-contact-row]');
  if (!original) return;

  const clone = original.cloneNode(true);
  clone.querySelector('[data-contact-value]').value = '';
  clone.querySelector('[data-contact-type]').selectedIndex = 0;

  if (isHumana) {
    const radio = clone.querySelector('[data-contact-preferred]');
    const hidden = clone.querySelector('[data-hidden-preferred]');
    if (radio) radio.checked = false;
    if (hidden) hidden.value = "false";
  }

  container.appendChild(clone);
  reindexarContactos(containerId, isHumana);
  clone.querySelector('[data-contact-value]').focus();
}

document.getElementById('agregar-contacto-humano')?.addEventListener('click', () => agregarContacto('contactos-humana-container', true));
document.getElementById('agregar-contacto-juridico')?.addEventListener('click', () => agregarContacto('contactos-juridica-container', false));

let contadorRepresentantesNuevos = 0;
document.getElementById('agregar-representante')?.addEventListener('click', () => {
  const container = document.getElementById('representantes-container');
  if (!container) return;
  const bloque = document.createElement('div');
  const nuevoId = `nuevo-${++contadorRepresentantesNuevos}`;
  bloque.className = 'card rep-block';
  bloque.dataset.representante = '';
  bloque.style.cssText = 'padding:16px;margin-bottom:16px;background:var(--bg-base)';
  bloque.innerHTML = `
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
      <h3 style="margin:0;font-size:1rem">Representante #<span data-rep-number></span></h3>
      <button type="button" class="btn btn-outline" data-remove-representante>Quitar</button>
    </div>
    <div class="form-row">
      <div class="form-group"><label for="rep-nombre-${nuevoId}">Nombre</label><input id="rep-nombre-${nuevoId}" class="form-input" data-rep-nombre required></div>
      <div class="form-group"><label for="rep-apellido-${nuevoId}">Apellido</label><input id="rep-apellido-${nuevoId}" class="form-input" data-rep-apellido required></div>
    </div>
    <div class="form-row">
      <div class="form-group"><label for="rep-contacto-tipo-${nuevoId}">Tipo</label>
        <select id="rep-contacto-tipo-${nuevoId}" class="filter-select" data-rep-contact-type>
          <option value="CORREO">Email</option><option value="WHATSAPP">WhatsApp</option><option value="SMS">SMS</option>
        </select>
      </div>
      <div class="form-group"><label for="rep-contacto-valor-${nuevoId}">Valor</label><input id="rep-contacto-valor-${nuevoId}" class="form-input" data-rep-contact-value required></div>
    </div>`;
  container.appendChild(bloque);
  reindexarRepresentantes();
  bloque.querySelector('[data-rep-nombre]').focus();
});

// --- QUITAR ELEMENTOS ---
document.addEventListener('click', event => {
  const removeContact = event.target.closest('[data-remove-contact]');
  if (removeContact) {
    const row = removeContact.closest('[data-contact-row]');
    const container = row.parentElement;
    const isHumana = container.id === 'contactos-humana-container';

    if (container.querySelectorAll('[data-contact-row]').length > 1) {
      row.remove();
      reindexarContactos(container.id, isHumana);

      if (isHumana) {
        // Si borró el preferido, selecciona el primero por defecto
        const radios = Array.from(container.querySelectorAll('[data-contact-preferred]'));
        if (radios.length > 0 && !radios.some(r => r.checked)) {
          radios[0].checked = true;
          container.querySelectorAll('[data-hidden-preferred]')[0].value = "true";
        }
      }
    } else {
      if (window.UICore) {
        window.UICore.mostrarToast('Atención', 'Debe conservar al menos un medio de contacto.', 'warning');
      }
    }
    return;
  }

  const removeRepresentative = event.target.closest('[data-remove-representante]');
  if (removeRepresentative) {
    removeRepresentative.closest('[data-representante]').remove();
    reindexarRepresentantes();
  }
});

// --- SINCRONIZAR PREFERIDO AL CAMBIAR RADIO ---
function sincronizarPreferidos(container) {
  if (!container) return;
  container.querySelectorAll('[data-contact-row]').forEach(fila => {
    const radio = fila.querySelector('[data-contact-preferred]');
    const hidden = fila.querySelector('[data-hidden-preferred]');
    if (radio && hidden) {
      hidden.value = radio.checked ? "true" : "false";
    }
  });
}

document.addEventListener('change', event => {
  const radio = event.target.closest('[data-contact-preferred]');
  if (radio) {
    sincronizarPreferidos(radio.closest('#contactos-humana-container'));
  }
});

// --- CONTROL DE FORMULARIOS ANTES DEL SUBMIT NATIVO ---
const formHumana = document.getElementById('form-perfil-humana');
if (formHumana) {
  formHumana.addEventListener('submit', event => {
    // 1. Sincronizar el radio button con el hidden input para Spring
    reindexarContactos('contactos-humana-container', true);
    sincronizarPreferidos(document.getElementById('contactos-humana-container'));
    const filas = formHumana.querySelectorAll('[data-contact-row]');
    let tieneCorreo = false;

    filas.forEach(fila => {
      if (fila.querySelector('[data-contact-type]').value === 'CORREO') tieneCorreo = true;
    });

    // Validación custom
    if (!tieneCorreo) {
      event.preventDefault();
      if(window.UICore) window.UICore.mostrarToast('Atención', 'Debe conservar al menos un correo electrónico.', 'danger');
      else alert('Debe conservar al menos un correo electrónico.');
      return;
    }

    // Dejar que se envíe el POST nativo
    const btn = formHumana.querySelector('button[type="submit"]');
    btn.disabled = true;
    btn.textContent = 'Guardando...';
  });
}

const formJuridica = document.getElementById('form-perfil-juridica');
if (formJuridica) {
  formJuridica.addEventListener('submit', event => {
    if (formJuridica.reportValidity()) {
      const btn = formJuridica.querySelector('button[type="submit"]');
      btn.disabled = true;
      btn.textContent = 'Guardando...';
    }
  });
}
