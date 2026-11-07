document.addEventListener('DOMContentLoaded', function () {
      // 1. Selector de tipo de donante con teclado (Accesibilidad)
      const radioCards = document.querySelectorAll('.type-selector-card');
      radioCards.forEach(card => {
        card.addEventListener('keydown', function (e) {
          if (e.key === ' ' || e.key === 'Enter') {
            e.preventDefault();
            const forId = card.getAttribute('for');
            if (forId) {
              const radio = document.getElementById(forId);
              if (radio) {
                radio.checked = true;
                radio.dispatchEvent(new Event('change', { bubbles: true }));
              }
            }
          }
        });
      });

      // 2. Medios de Contacto Dinámicos y sincronización de Preferido único
      const contactosContainer = document.getElementById('contactos-container');
      const btnAgregarContacto = document.getElementById('btn-agregar-contacto');

      function sincronizarPreferido() {
        const rows = contactosContainer.querySelectorAll('.contacto-row');
        let algunoMarcado = false;
        rows.forEach(row => {
          const radio = row.querySelector('.contacto-preferido-radio');
          if (radio && radio.checked) algunoMarcado = true;
        });

        // Si ninguno está marcado y hay filas, marcamos el primero por defecto
        if (!algunoMarcado && rows.length > 0) {
          const primerRadio = rows[0].querySelector('.contacto-preferido-radio');
          if (primerRadio) primerRadio.checked = true;
        }

        // Actualizar los inputs hidden asociados
        rows.forEach(row => {
          const radio = row.querySelector('.contacto-preferido-radio');
          const hidden = row.querySelector('.contacto-preferido-hidden');
          if (radio && hidden) {
            hidden.value = radio.checked ? "true" : "false";
          }
        });
      }

      function reindexarContactos() {
        const rows = contactosContainer.querySelectorAll('.contacto-row');
        rows.forEach((row, index) => {
          const selectTipo = row.querySelector('.contacto-tipo');
          const inputValor = row.querySelector('.contacto-valor');
          const inputHidden = row.querySelector('.contacto-preferido-hidden');
          if (selectTipo) selectTipo.name = `contactos[${index}].tipo`;
          if (inputValor) inputValor.name = `contactos[${index}].valor`;
          if (inputHidden) inputHidden.name = `contactos[${index}].esPreferido`;
        });
        sincronizarPreferido();
      }

      if (contactosContainer) {
        sincronizarPreferido();

        contactosContainer.addEventListener('change', function (e) {
          if (e.target.classList.contains('contacto-preferido-radio')) {
            sincronizarPreferido();
          }
        });

        if (btnAgregarContacto) {
          btnAgregarContacto.addEventListener('click', function () {
            const rows = contactosContainer.querySelectorAll('.contacto-row');
            const newIndex = rows.length;

            const newRow = document.createElement('div');
            newRow.className = 'contacto-row';
            newRow.innerHTML = `
              <select class="filter-select contacto-tipo" name="contactos[${newIndex}].tipo" aria-label="Tipo de medio de contacto">
                <option value="CORREO" selected>Correo Electrónico</option>
                <option value="WHATSAPP">WhatsApp</option>
                <option value="SMS">SMS / Teléfono</option>
              </select>
              <input type="text" class="form-input contacto-valor" name="contactos[${newIndex}].valor" placeholder="contacto@ejemplo.com o +54 9 11..." required>
              <label class="contacto-preferido-label" title="Marcar como medio de contacto preferido (único)">
                <input type="radio" name="contactoPreferidoRadio" class="contacto-preferido-radio">
                <input type="hidden" class="contacto-preferido-hidden" name="contactos[${newIndex}].esPreferido" value="false">
                <span>Preferido</span>
              </label>
              <button type="button" class="btn btn-outline btn-quitar-contacto" aria-label="Quitar este medio de contacto">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
              </button>
            `;
            contactosContainer.appendChild(newRow);
            reindexarContactos();
            newRow.querySelector('.contacto-valor').focus();
          });

          contactosContainer.addEventListener('click', function (e) {
            const btnQuitar = e.target.closest('.btn-quitar-contacto');
            if (btnQuitar) {
              const rows = contactosContainer.querySelectorAll('.contacto-row');
              if (rows.length > 1) {
                const wasChecked = btnQuitar.closest('.contacto-row').querySelector('.contacto-preferido-radio')?.checked;
                btnQuitar.closest('.contacto-row').remove();
                if (wasChecked) {
                  const firstRadio = contactosContainer.querySelector('.contacto-preferido-radio');
                  if (firstRadio) firstRadio.checked = true;
                }
                reindexarContactos();
              } else {
                const input = rows[0].querySelector('.contacto-valor');
                if (input) input.value = '';
              }
            }
          });
        }
      }

      // 3. Representantes Dinámicos para Persona Jurídica
      const repsContainer = document.getElementById('representantes-container');
      const btnAgregarRep = document.getElementById('btn-agregar-rep');

      function reindexarRepresentantes() {
        const blocks = repsContainer.querySelectorAll('.rep-block');
        blocks.forEach((block, index) => {
          const numberSpan = block.querySelector('.rep-number');
          if (numberSpan) numberSpan.textContent = (index + 1);

          const inputNombre = block.querySelector('.rep-nombre');
          const inputApellido = block.querySelector('.rep-apellido');
          const selectTipo = block.querySelector('.rep-tipo-contacto');
          const inputValor = block.querySelector('.rep-valor-contacto');

          if (inputNombre) {
            inputNombre.name = `representantes[${index}].nombre`;
            inputNombre.id = `rep-nombre-${index}`;
          }
          if (inputApellido) {
            inputApellido.name = `representantes[${index}].apellido`;
            inputApellido.id = `rep-apellido-${index}`;
          }
          if (selectTipo) selectTipo.name = `representantes[${index}].tipoContacto`;
          if (inputValor) inputValor.name = `representantes[${index}].valorContacto`;
        });
      }

      if (btnAgregarRep && repsContainer) {
        btnAgregarRep.addEventListener('click', function () {
          const blocks = repsContainer.querySelectorAll('.rep-block');
          const newIndex = blocks.length;

          const newBlock = document.createElement('div');
          newBlock.className = 'card rep-block';
          newBlock.innerHTML = `
            <div class="rep-header">
              <h3>Representante #<span class="rep-number">${newIndex + 1}</span></h3>
              <button type="button" class="btn btn-outline btn-quitar-rep" aria-label="Quitar este representante">Quitar</button>
            </div>
            <div class="form-row">
              <div class="form-group flex-1">
                <label for="rep-nombre-${newIndex}">Nombre <span class="required" aria-hidden="true">*</span></label>
                <input type="text" id="rep-nombre-${newIndex}" class="form-input rep-nombre" name="representantes[${newIndex}].nombre" placeholder="Nombre completo" required aria-required="true">
              </div>
              <div class="form-group flex-1">
                <label for="rep-apellido-${newIndex}">Apellido <span class="required" aria-hidden="true">*</span></label>
                <input type="text" id="rep-apellido-${newIndex}" class="form-input rep-apellido" name="representantes[${newIndex}].apellido" placeholder="Apellido" required aria-required="true">
              </div>
            </div>
            <div class="form-row">
              <div class="form-group flex-1">
                <label>Medio de Contacto del Representante <span class="required" aria-hidden="true">*</span></label>
                <div class="contacto-inline">
                  <select class="filter-select rep-tipo-contacto" name="representantes[${newIndex}].tipoContacto">
                    <option value="CORREO" selected>Correo</option>
                    <option value="WHATSAPP">WhatsApp</option>
                    <option value="SMS">Teléfono / SMS</option>
                  </select>
                  <input type="text" class="form-input rep-valor-contacto" name="representantes[${newIndex}].valorContacto" placeholder="contacto@empresa.com" required aria-required="true">
                </div>
              </div>
            </div>
          `;
          repsContainer.appendChild(newBlock);
          newBlock.querySelector('.rep-nombre').focus();
        });

        repsContainer.addEventListener('click', function (e) {
          const btnQuitar = e.target.closest('.btn-quitar-rep');
          if (btnQuitar) {
            const blocks = repsContainer.querySelectorAll('.rep-block');
            if (blocks.length > 1) {
              btnQuitar.closest('.rep-block').remove();
              reindexarRepresentantes();
            } else {
              const inputs = blocks[0].querySelectorAll('input');
              inputs.forEach(input => input.value = '');
            }
          }
        });
      }

      // 4. Alert Feedback dismiss
      document.querySelectorAll('.alert-dismiss-btn').forEach(btn => {
        btn.addEventListener('click', function () {
          const alert = this.closest('.alert-feedback');
          if (alert) alert.remove();
        });
      });
    
      // 5. Historial de Importaciones - Polling cada 4 segundos
      const modalImportaciones = document.getElementById('modal-importaciones');
      const importacionesTbody = document.getElementById('importaciones-tbody');
      const importacionesLoading = document.getElementById('importaciones-loading');
      const importacionesEmpty = document.getElementById('importaciones-empty');
      const importacionesTableWrapper = document.getElementById('importaciones-table-wrapper');
      const btnRefrescarImportaciones = document.getElementById('btn-refrescar-importaciones');

      let pollingImportacionesInterval = null;

      async function fetchImportaciones() {
        try {
          const response = await fetch('/admin/donantes/importaciones', {
            headers: { 'Accept': 'application/json' }
          });
          if (!response.ok) {
            console.error('Error al consultar importaciones:', response.status);
            return;
          }
          const importaciones = await response.json();
          renderImportaciones(importaciones);
        } catch (err) {
          console.error('Error de red al consultar importaciones:', err);
        }
      }

      function renderImportaciones(lista) {
        if (!importacionesLoading || !importacionesEmpty || !importacionesTableWrapper || !importacionesTbody) return;

        importacionesLoading.style.display = 'none';

        if (!lista || lista.length === 0) {
          importacionesEmpty.style.display = 'block';
          importacionesTableWrapper.style.display = 'none';
          return;
        }

        importacionesEmpty.style.display = 'none';
        importacionesTableWrapper.style.display = 'block';

        let html = '';
        lista.forEach(imp => {
          const estado = imp.estado || 'EN_PROCESO';
          let badgeEstado = '';
          let progresoHtml = '';

          if (estado === 'FINALIZADA') {
            badgeEstado = '<span class="badge badge-success">FINALIZADA</span>';
            progresoHtml = `
              <div style="width: 100%; min-width: 130px;">
                <div style="display: flex; justify-content: space-between; align-items: center; font-size: 0.75rem; margin-bottom: 3px;">
                  <span style="color: var(--color-success); font-weight: 600;">Completado</span>
                  <strong style="color: var(--color-success);">100%</strong>
                </div>
                <div class="progress-track" style="margin: 0; height: 6px;">
                  <div class="progress-bar" style="width: 100%; background: var(--color-success);"></div>
                </div>
              </div>
            `;
          } else if (estado === 'ERROR') {
            badgeEstado = '<span class="badge badge-danger">ERROR</span>';
            progresoHtml = '<span style="color: var(--color-danger); font-size: 0.8rem; font-weight: 600; white-space: nowrap;">Interrumpido</span>';
          } else {
            // EN_PROCESO
            const pct = (imp.porcentaje !== null && imp.porcentaje !== undefined) ? imp.porcentaje : 0;
            badgeEstado = '<span class="badge badge-info">EN PROCESO</span>';
            progresoHtml = `
              <div style="width: 100%; min-width: 130px;">
                <div style="display: flex; justify-content: space-between; align-items: center; font-size: 0.75rem; margin-bottom: 3px;">
                  <span style="color: var(--color-info); font-weight: 600;">Procesando...</span>
                  <strong style="font-size: 0.8rem; color: var(--text-primary);">${pct}%</strong>
                </div>
                <div class="progress-track" style="margin: 0; height: 6px;">
                  <div class="progress-bar" style="width: ${pct}%; background: var(--color-info);"></div>
                </div>
              </div>
            `;
          }

          html += `
            <tr>
              <td style="font-weight: 600; color: var(--text-primary); font-variant-numeric: tabular-nums;">#${imp.id}</td>
              <td style="color: var(--text-secondary); font-size: 0.85rem; white-space: nowrap;">${imp.fecha || '-'}</td>
              <td style="white-space: nowrap;">${badgeEstado}</td>
              <td style="text-align: right; color: ${(imp.exitos > 0) ? 'var(--color-success)' : 'var(--text-muted)'}; font-weight: ${(imp.exitos > 0) ? '600' : 'normal'}; font-variant-numeric: tabular-nums; white-space: nowrap;">${(imp.exitos || 0).toLocaleString()}</td>
              <td style="text-align: right; color: ${(imp.fallos > 0) ? 'var(--color-danger)' : 'var(--text-muted)'}; font-weight: ${(imp.fallos > 0) ? '600' : 'normal'}; font-variant-numeric: tabular-nums; white-space: nowrap;">${(imp.fallos || 0).toLocaleString()}</td>
              <td>${progresoHtml}</td>
            </tr>
          `;
        });

        importacionesTbody.innerHTML = html;
      }

      function iniciarPolling() {
        if (!pollingImportacionesInterval) {
          fetchImportaciones();
          pollingImportacionesInterval = setInterval(fetchImportaciones, 4000);
        }
      }

      function detenerPolling() {
        if (pollingImportacionesInterval) {
          clearInterval(pollingImportacionesInterval);
          pollingImportacionesInterval = null;
        }
      }

      function checkModalImportacionesActivo() {
        const modalVisible = modalImportaciones && (
          modalImportaciones.classList.contains('is-active') ||
          window.location.hash === '#modal-importaciones'
        ) && !modalImportaciones.classList.contains('is-closed');

        if (modalVisible) {
          iniciarPolling();
        } else {
          detenerPolling();
        }
      }

      window.addEventListener('hashchange', checkModalImportacionesActivo);
      checkModalImportacionesActivo();

      if (modalImportaciones) {
        const observer = new MutationObserver(checkModalImportacionesActivo);
        observer.observe(modalImportaciones, { attributes: true, attributeFilter: ['class'] });
      }

      if (btnRefrescarImportaciones) {
        btnRefrescarImportaciones.addEventListener('click', function () {
          fetchImportaciones();
        });
      }

      document.querySelectorAll('a[href="#modal-importaciones"]').forEach(btn => {
        btn.addEventListener('click', function () {
          setTimeout(iniciarPolling, 50);
        });
      });

      document.querySelectorAll('#modal-importaciones a[href="#"], #modal-importaciones .modal-close').forEach(btn => {
        btn.addEventListener('click', function () {
          detenerPolling();
        });
      });

      // 6. Carga de archivo CSV para Importación en Lote (Drag & Drop + Selección)
      const csvInput = document.getElementById('csv-file');
      const dropzone = document.querySelector('label[for="csv-file"]');
      const dropzoneText = document.getElementById('dropzone-text');
      const dropzoneHint = document.getElementById('dropzone-hint');
      const btnSubmitImportar = document.getElementById('btn-submit-importar');
      const formImportar = document.getElementById('form-importar-csv');

      function actualizarDropzoneConArchivo(file) {
        if (!file) return;
        if (dropzoneText) dropzoneText.textContent = file.name;
        if (dropzoneHint) {
          const sizeKB = (file.size / 1024).toFixed(1);
          dropzoneHint.textContent = `Archivo seleccionado (${sizeKB} KB). Listo para importar.`;
        }
        if (btnSubmitImportar) btnSubmitImportar.removeAttribute('disabled');
      }

      function resetearDropzone() {
        if (dropzoneText) dropzoneText.textContent = 'Arrastre su archivo aquí o haga clic para seleccionarlo';
        if (dropzoneHint) dropzoneHint.textContent = 'Formato CSV - Máximo 20.000 filas por archivo';
        if (btnSubmitImportar) btnSubmitImportar.setAttribute('disabled', 'true');
      }

      if (csvInput && btnSubmitImportar) {
        csvInput.addEventListener('change', function () {
          if (this.files && this.files.length > 0) {
            actualizarDropzoneConArchivo(this.files[0]);
          } else {
            resetearDropzone();
          }
        });

        if (dropzone) {
          ['dragenter', 'dragover'].forEach(eventName => {
            dropzone.addEventListener(eventName, e => {
              e.preventDefault();
              e.stopPropagation();
              dropzone.classList.add('is-dragover');
            });
          });

          ['dragleave', 'drop'].forEach(eventName => {
            dropzone.addEventListener(eventName, e => {
              e.preventDefault();
              e.stopPropagation();
              dropzone.classList.remove('is-dragover');
            });
          });

          dropzone.addEventListener('drop', e => {
            const dt = e.dataTransfer;
            const files = dt && dt.files;
            if (files && files.length > 0) {
              csvInput.files = files;
              actualizarDropzoneConArchivo(files[0]);
            }
          });
        }

        if (formImportar) {
          formImportar.addEventListener('submit', function () {
            btnSubmitImportar.setAttribute('disabled', 'true');
            btnSubmitImportar.textContent = 'Procesando importación...';
          });
        }
      }

    });
