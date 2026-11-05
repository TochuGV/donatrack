// 1. Manejo del botón "Quitar"
document.addEventListener('click', event => {
    const removeRepresentative = event.target.closest('[data-remove-representante]');
    if (removeRepresentative) {
        removeRepresentative.closest('[data-representante]').remove();
        reindexarRepresentantes(); // Reindexar los inputs tras borrar
    }
});

// 2. Función crucial: Reindexa los atributos 'name' para que Spring reciba la Lista sin saltos
function reindexarRepresentantes() {
    const sinRepresentantes = document.getElementById('sin-representantes');
    const bloques = document.querySelectorAll('[data-representante]');

    if (sinRepresentantes) {
        sinRepresentantes.hidden = bloques.length !== 0;
    }

    bloques.forEach((bloque, index) => {
        // Actualizar número visual (Representante #1, #2...)
        const numero = bloque.querySelector('[data-rep-number]');
        if (numero) numero.textContent = String(index + 1);

        // Actualizar los "name" para el binding automático de @ModelAttribute en el Backend
        const idInput = bloque.querySelector('[data-rep-id-input]');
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

// 3. Manejo del botón "+ Agregar representante"
let contadorRepresentantesNuevos = 0;
document.getElementById('agregar-representante')?.addEventListener('click', () => {
    const container = document.getElementById('representantes-container');
    if (!container) return;
    const bloque = document.createElement('div');
    const nuevoId = `nuevo-${++contadorRepresentantesNuevos}`;
    bloque.className = 'card rep-block';
    bloque.dataset.representante = '';
    bloque.style.cssText = 'padding:16px;margin-bottom:16px;background:var(--bg-base)';

    // Inyectamos el HTML limpio, los 'name' se agregarán automáticamente en la función reindexar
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
      <div class="form-group"><label for="rep-contacto-tipo-${nuevoId}">Tipo de contacto</label>
        <select id="rep-contacto-tipo-${nuevoId}" class="filter-select" data-rep-contact-type aria-label="Tipo de contacto del representante">
          <option value="CORREO">Email</option><option value="WHATSAPP">WhatsApp</option><option value="SMS">SMS</option>
        </select>
      </div>
      <div class="form-group"><label for="rep-contacto-valor-${nuevoId}">Valor del contacto</label><input id="rep-contacto-valor-${nuevoId}" class="form-input" data-rep-contact-value required></div>
    </div>`;

    container.appendChild(bloque);

    // Llamamos a la función para que asigne los 'name' correspondientes (ej. representantes[2].nombre)
    reindexarRepresentantes();
    bloque.querySelector('[data-rep-nombre]').focus();
});

// 4. Intercepción del Submit Nativo
const formEntidad = document.getElementById('form-perfil-entidad');
if (formEntidad) {
    formEntidad.addEventListener('submit', event => {
        // Verificamos si los campos requeridos HTML5 están completos
        if (!formEntidad.reportValidity()) {
            event.preventDefault();
            return;
        }

        // Bloqueamos el botón para evitar doble envío accidental mientras la página recarga
        const boton = formEntidad.querySelector('button[type="submit"]');
        boton.disabled = true;
        boton.textContent = 'Guardando...';

        // IMPORTANTE: NO usamos event.preventDefault() aquí.
        // El navegador se encargará de hacer el POST nativo al servidor enviando todos los 'name'.
    });
}
