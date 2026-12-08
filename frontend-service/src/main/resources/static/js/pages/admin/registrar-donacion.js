(function () {
  'use strict';

  function inicializarRegistroDonacion() {
    // -------------------------------------------------------------------------
    // CARGA DE DATOS DESDE EL SERVIDOR
    // -------------------------------------------------------------------------
    function cargarSubcategoriasSeguras() {
      // 1. Priorizar lectura desde script tag JSON (fuente canónica generada por Jackson en Spring Boot)
      const scriptSubcat = document.getElementById('subcategorias-data');
      if (scriptSubcat && scriptSubcat.textContent) {
        try {
          let raw = scriptSubcat.textContent.trim();
          if (raw.includes('&quot;') || raw.includes('&amp;') || raw.includes('&#')) {
            const dec = document.createElement('textarea');
            dec.innerHTML = raw;
            raw = dec.value;
          }
          const parsed = JSON.parse(raw);
          if (Array.isArray(parsed) && parsed.length > 0 && parsed[0] && parsed[0].id !== undefined) {
            return parsed;
          }
        } catch (e) {
          console.error('Error al parsear subcategorias-data JSON:', e);
        }
      }

      // Fallback por si estuvieran disponibles datos válidos en window
      if (window.__SUBCATEGORIAS_DATA__ && Array.isArray(window.__SUBCATEGORIAS_DATA__)) {
        if (window.__SUBCATEGORIAS_DATA__.length > 0 && window.__SUBCATEGORIAS_DATA__[0] && window.__SUBCATEGORIAS_DATA__[0].id !== undefined) {
          return window.__SUBCATEGORIAS_DATA__;
        }
      }

      return [];
    }

    const subcategorias = cargarSubcategoriasSeguras();

    // -------------------------------------------------------------------------
    // BUSCADOR Y SELECCIÓN DE DONANTE
    // -------------------------------------------------------------------------
    const inputBuscar = document.getElementById('buscar-donante');
    const inputGroupBuscar = document.getElementById('buscar-donante-input-group');
    const btnLimpiarBusqueda = document.getElementById('btn-limpiar-busqueda');
    const btnBuscarDonante = document.getElementById('btn-buscar-donante');
    const listaResultados = document.getElementById('lista-donantes');
    const emptyStateDonantes = document.getElementById('empty-state-donantes');
    const emptyStateMsg = document.getElementById('empty-state-donantes-msg');
    const hintContainer = document.getElementById('donante-search-hint');
    const hintText = document.getElementById('donante-search-hint-text');
    const hintCounter = document.getElementById('donante-search-counter');
    const statusLive = document.getElementById('status-donantes-live');
    const cardConfirmacion = document.getElementById('donante-confirmacion');
    const wrapperBuscador = document.getElementById('buscador-donante-wrapper');
    const btnCambiarDonante = document.getElementById('btn-cambiar-donante');
    const hiddenIdDonante = document.getElementById('hidden-id-donante');
    const hiddenTipoDonante = document.getElementById('hidden-tipo-donante');
    const spanNombreDonante = document.getElementById('confirm-nombre-donante');
    const spanDocDonante = document.getElementById('confirm-doc-donante');
    const spanTipoDonante = document.getElementById('confirm-tipo-donante');

    // Elementos y estado de paginación de donantes
    const paginacionDonantes = document.getElementById('donantes-pagination');
    const paginacionDonantesInfo = document.getElementById('donantes-pagination-info');
    const btnDonantePagPrev = document.getElementById('btn-donante-pag-prev');
    const btnDonantePagNext = document.getElementById('btn-donante-pag-next');

    let queryActualDonantes = '';
    let paginaActualDonantes = 0;
    let totalPaginasDonantes = 0;
    const TAMANO_PAGINA_DONANTES = 10;
    let searchDebounceTimer = null;

    function ocultarPaginacionDonantes() {
      if (paginacionDonantes) {
        paginacionDonantes.classList.add('is-hidden');
      }
    }

    function actualizarEstadoIndicadorBusqueda() {
      if (!inputBuscar) return;
      const query = inputBuscar.value.trim();
      const len = query.length;

      // Visibilidad del botón de limpieza
      if (btnLimpiarBusqueda) {
        btnLimpiarBusqueda.classList.toggle('is-hidden', inputBuscar.value.length === 0);
      }

      // Limpiar advertencia ante nueva escritura
      if (inputGroupBuscar) inputGroupBuscar.classList.remove('has-warning');
      if (hintContainer) hintContainer.classList.remove('is-warning');
      inputBuscar.removeAttribute('aria-invalid');

      if (len === 0) {
        if (hintContainer) hintContainer.classList.remove('is-ready');
        if (hintText) hintText.textContent = 'Mínimo 3 caracteres para iniciar la búsqueda';
        if (hintCounter) hintCounter.textContent = '0/3';
        if (btnBuscarDonante) btnBuscarDonante.classList.remove('btn-search-trigger--ready');
      } else if (len < 3) {
        if (hintContainer) hintContainer.classList.remove('is-ready');
        const faltan = 3 - len;
        if (hintText) hintText.textContent = `Ingrese ${faltan} caracter${faltan > 1 ? 'es' : ''} más para buscar`;
        if (hintCounter) hintCounter.textContent = `${len}/3`;
        if (btnBuscarDonante) btnBuscarDonante.classList.remove('btn-search-trigger--ready');
      } else {
        if (hintContainer) hintContainer.classList.add('is-ready');
        if (hintText) hintText.textContent = 'Listo para buscar (presione Enter o clic en Buscar)';
        if (hintCounter) hintCounter.textContent = `${len} letras ✓`;
        if (btnBuscarDonante) btnBuscarDonante.classList.add('btn-search-trigger--ready');
      }
    }

    function seleccionarDonante(donante) {
      if (!donante) return;

      if (hiddenIdDonante) hiddenIdDonante.value = donante.id;
      if (hiddenTipoDonante) hiddenTipoDonante.value = donante.tipo;

      if (spanNombreDonante) spanNombreDonante.textContent = donante.nombreCompleto;
      if (spanDocDonante) spanDocDonante.textContent = donante.documento ? `Documento: ${donante.documento}` : '';
      if (spanTipoDonante) {
        spanTipoDonante.textContent = donante.tipo === 'HUMANA' ? 'Persona Humana' : 'Persona Jurídica';
        spanTipoDonante.className = `badge ${donante.tipo === 'HUMANA' ? 'badge-info' : 'badge-warning'}`;
      }

      if (listaResultados) {
        listaResultados.innerHTML = '';
        listaResultados.classList.add('is-hidden');
      }
      ocultarPaginacionDonantes();
      if (emptyStateDonantes) emptyStateDonantes.classList.add('is-hidden');
      if (wrapperBuscador) wrapperBuscador.classList.add('is-hidden');
      if (cardConfirmacion) cardConfirmacion.classList.remove('is-hidden');

      if (statusLive) {
        statusLive.textContent = `Donante seleccionado: ${donante.nombreCompleto}`;
      }

      if (btnCambiarDonante) {
        btnCambiarDonante.focus();
      }
    }

    function deseleccionarDonante() {
      if (hiddenIdDonante) hiddenIdDonante.value = '';
      if (hiddenTipoDonante) hiddenTipoDonante.value = '';

      ocultarPaginacionDonantes();
      paginaActualDonantes = 0;
      totalPaginasDonantes = 0;
      queryActualDonantes = '';

      if (cardConfirmacion) cardConfirmacion.classList.add('is-hidden');
      if (wrapperBuscador) wrapperBuscador.classList.remove('is-hidden');
      if (emptyStateDonantes) emptyStateDonantes.classList.add('is-hidden');
      if (listaResultados) {
        listaResultados.innerHTML = '';
        listaResultados.classList.add('is-hidden');
      }

      if (inputBuscar) {
        inputBuscar.value = '';
        actualizarEstadoIndicadorBusqueda();
        inputBuscar.focus();
      }

      if (statusLive) {
        statusLive.textContent = 'Selección de donante cancelada. Ingrese un término para buscar.';
      }
    }

    function ejecutarBusquedaDonantes(pagina = 0) {
      clearTimeout(searchDebounceTimer);
      if (!inputBuscar) return;
      const query = inputBuscar.value.trim();

      if (query.length < 3) {
        // Alerta: longitud mínima requerida
        if (inputGroupBuscar) {
          inputGroupBuscar.classList.remove('has-warning');
          void inputGroupBuscar.offsetWidth; // Forzar re-trigger del keyframe shake
          inputGroupBuscar.classList.add('has-warning');
        }
        if (hintContainer) {
          hintContainer.classList.remove('is-ready');
          hintContainer.classList.add('is-warning');
        }
        if (hintText) {
          hintText.textContent = '⚠️ Ingrese al menos 3 caracteres para iniciar la búsqueda';
        }
        if (hintCounter) {
          hintCounter.textContent = `${query.length}/3`;
        }
        inputBuscar.setAttribute('aria-invalid', 'true');
        if (statusLive) {
          statusLive.textContent = 'Atención: Debe ingresar al menos 3 caracteres para iniciar la búsqueda.';
        }
        if (listaResultados) {
          listaResultados.innerHTML = '';
          listaResultados.classList.add('is-hidden');
        }
        ocultarPaginacionDonantes();
        if (emptyStateDonantes) emptyStateDonantes.classList.add('is-hidden');
        inputBuscar.focus();
        return;
      }

      queryActualDonantes = query;
      paginaActualDonantes = pagina;
      actualizarEstadoIndicadorBusqueda();

      // Estado de carga
      if (btnBuscarDonante) {
        btnBuscarDonante.disabled = true;
        btnBuscarDonante.setAttribute('aria-busy', 'true');
        const icon = btnBuscarDonante.querySelector('.search-trigger-icon');
        const spinner = btnBuscarDonante.querySelector('.search-trigger-spinner');
        if (icon) icon.classList.add('is-hidden');
        if (spinner) spinner.classList.remove('is-hidden');
      }

      if (emptyStateDonantes) emptyStateDonantes.classList.add('is-hidden');
      if (listaResultados) {
        listaResultados.innerHTML = '<li class="search-result-item" style="cursor: default; color: var(--text-secondary);">Buscando donantes...</li>';
        listaResultados.classList.remove('is-hidden');
      }
      ocultarPaginacionDonantes();
      if (statusLive) statusLive.textContent = 'Buscando donantes...';

      fetch(`/api/admin/donantes?q=${encodeURIComponent(query)}&page=${pagina}&size=${TAMANO_PAGINA_DONANTES}`)
        .then(response => {
          if (!response.ok) {
            return response.json().then(err => { throw new Error(err.message || 'Error al buscar donantes'); });
          }
          return response.json();
        })
        .then(data => {
          if (!listaResultados) return;
          listaResultados.innerHTML = '';
          const resultados = (data && data.content) ? data.content : [];

                    if (resultados.length === 0) {
            listaResultados.innerHTML = '';
            listaResultados.classList.add('is-hidden');
            ocultarPaginacionDonantes();
            if (emptyStateDonantes) {
              emptyStateDonantes.classList.remove('is-hidden');
              if (emptyStateMsg) {
                emptyStateMsg.textContent = `No se encontraron donantes para "\". ¿Desea registrar uno nuevo?`;
              }
            }
            if (statusLive) statusLive.textContent = `No se encontraron donantes para "\".`;
            return;
          }

          if (emptyStateDonantes) emptyStateDonantes.classList.add('is-hidden');

          resultados.forEach(d => {
            const li = document.createElement('li');
            li.className = 'search-result-item';
            li.setAttribute('role', 'option');
            li.setAttribute('tabindex', '0');

            const infoDiv = document.createElement('div');
            const strongName = document.createElement('span');
            strongName.className = 'search-result-name';
            strongName.textContent = d.nombreCompleto;

            const spanDoc = document.createElement('span');
            spanDoc.className = 'search-result-doc';
            spanDoc.textContent = d.documento ? ` - ${d.documento}` : '';

            infoDiv.appendChild(strongName);
            infoDiv.appendChild(spanDoc);

            const badgeTipo = document.createElement('span');
            badgeTipo.className = `badge ${d.tipo === 'HUMANA' ? 'badge-info' : 'badge-warning'}`;
            badgeTipo.style.fontSize = '0.75rem';
            badgeTipo.textContent = d.tipo === 'HUMANA' ? 'Humana' : 'Jurídica';

            li.appendChild(infoDiv);
            li.appendChild(badgeTipo);

            function clickHandler() {
              seleccionarDonante(d);
            }

            li.addEventListener('click', clickHandler);
            li.addEventListener('keydown', (e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                clickHandler();
              }
            });

            listaResultados.appendChild(li);
          });

          listaResultados.classList.remove('is-hidden');
          inputBuscar.setAttribute('aria-expanded', 'true');

          totalPaginasDonantes = data.totalPages || 0;
          paginaActualDonantes = data.currentPage || 0;
          const totalElements = data.totalElements || resultados.length;

          if (totalPaginasDonantes > 1 && paginacionDonantes) {
            paginacionDonantes.classList.remove('is-hidden');
            if (paginacionDonantesInfo) {
              paginacionDonantesInfo.textContent = `Página ${paginaActualDonantes + 1} de ${totalPaginasDonantes} (${totalElements} donantes)`;
            }
            if (btnDonantePagPrev) {
              btnDonantePagPrev.disabled = paginaActualDonantes <= 0;
            }
            if (btnDonantePagNext) {
              btnDonantePagNext.disabled = paginaActualDonantes >= totalPaginasDonantes - 1;
            }
          } else {
            ocultarPaginacionDonantes();
          }

          if (statusLive) {
            statusLive.textContent = `Se encontraron ${totalElements} donante(s) (Página ${paginaActualDonantes + 1} de ${Math.max(1, totalPaginasDonantes)}). Use las flechas o tabulador para seleccionar.`;
          }
        })
        .catch(err => {
          if (listaResultados) {
            listaResultados.innerHTML = '';
            listaResultados.classList.add('is-hidden');
          }
          ocultarPaginacionDonantes();
          if (emptyStateDonantes) {
            emptyStateDonantes.classList.remove('is-hidden');
            if (emptyStateMsg) {
              emptyStateMsg.textContent = err.message || 'Error al conectar con el servidor.';
            }
          }
          if (statusLive) statusLive.textContent = err.message || 'Error al consultar donantes.';
        })
        .finally(() => {
          if (btnBuscarDonante) {
            btnBuscarDonante.disabled = false;
            btnBuscarDonante.removeAttribute('aria-busy');
            const icon = btnBuscarDonante.querySelector('.search-trigger-icon');
            const spinner = btnBuscarDonante.querySelector('.search-trigger-spinner');
            if (icon) icon.classList.remove('is-hidden');
            if (spinner) spinner.classList.add('is-hidden');
          }
        });
    }

    if (btnDonantePagPrev) {
      btnDonantePagPrev.addEventListener('click', (e) => {
        e.preventDefault();
        if (paginaActualDonantes > 0) {
          ejecutarBusquedaDonantes(paginaActualDonantes - 1);
        }
      });
    }

    if (btnDonantePagNext) {
      btnDonantePagNext.addEventListener('click', (e) => {
        e.preventDefault();
        if (paginaActualDonantes < totalPaginasDonantes - 1) {
          ejecutarBusquedaDonantes(paginaActualDonantes + 1);
        }
      });
    }

    if (btnCambiarDonante) {
      btnCambiarDonante.addEventListener('click', deseleccionarDonante);
    }

    if (btnBuscarDonante) {
      btnBuscarDonante.addEventListener('click', () => ejecutarBusquedaDonantes(0));
    }

    if (btnLimpiarBusqueda) {
      btnLimpiarBusqueda.addEventListener('click', () => {
        clearTimeout(searchDebounceTimer);
        if (inputBuscar) {
          inputBuscar.value = '';
          actualizarEstadoIndicadorBusqueda();
          inputBuscar.focus();
        }
        if (listaResultados) {
          listaResultados.innerHTML = '';
          listaResultados.classList.add('is-hidden');
        }
        ocultarPaginacionDonantes();
        paginaActualDonantes = 0;
        totalPaginasDonantes = 0;
        queryActualDonantes = '';
        if (emptyStateDonantes) emptyStateDonantes.classList.add('is-hidden');
        if (statusLive) statusLive.textContent = 'Término de búsqueda borrado.';
      });
    }

        if (inputBuscar) {
      const procesarEntradaBuscador = () => {
        actualizarEstadoIndicadorBusqueda();
        clearTimeout(searchDebounceTimer);
        const q = inputBuscar.value.trim();
        if (q.length >= 3) {
          searchDebounceTimer = setTimeout(() => {
            ejecutarBusquedaDonantes(0);
          }, 350);
        } else {
          if (listaResultados) {
            listaResultados.innerHTML = '';
            listaResultados.classList.add('is-hidden');
          }
          ocultarPaginacionDonantes();
          if (emptyStateDonantes) emptyStateDonantes.classList.add('is-hidden');
        }
      };

      inputBuscar.addEventListener('input', procesarEntradaBuscador);
      inputBuscar.addEventListener('change', procesarEntradaBuscador);

      inputBuscar.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
          e.preventDefault();
          clearTimeout(searchDebounceTimer);
          ejecutarBusquedaDonantes(0);
        } else if (e.key === 'Escape') {
          clearTimeout(searchDebounceTimer);
          if (listaResultados) listaResultados.classList.add('is-hidden');
          ocultarPaginacionDonantes();
          inputBuscar.setAttribute('aria-expanded', 'false');
        }
      });
    }

    // Cerrar resultados al hacer click fuera
    document.addEventListener('click', (e) => {
      if (wrapperBuscador && !wrapperBuscador.contains(e.target)) {
        if (listaResultados) listaResultados.classList.add('is-hidden');
        ocultarPaginacionDonantes();
        if (inputBuscar) inputBuscar.setAttribute('aria-expanded', 'false');
      }
    });

    // Si la página se cargó con donante ya preseleccionado en campos ocultos
    if (hiddenIdDonante && hiddenIdDonante.value && hiddenTipoDonante && hiddenTipoDonante.value) {
      if (spanNombreDonante && spanNombreDonante.textContent.trim()) {
        if (cardConfirmacion) cardConfirmacion.classList.remove('is-hidden');
        if (wrapperBuscador) wrapperBuscador.classList.add('is-hidden');
      }
    }

    // -------------------------------------------------------------------------
    // SUBCATEGORÍAS
    // -------------------------------------------------------------------------
    function actualizarSubcategoriasEnBloque(bloque, subcategoriaPreseleccionadaId = null) {
      const selectCat = bloque.querySelector('.select-categoria-bien');
      const selectSubcat = bloque.querySelector('.select-subcategoria-bien');
      if (!selectCat || !selectSubcat) return;

      const catId = selectCat.value ? Number(selectCat.value) : null;
      selectSubcat.innerHTML = '';

      const optDefault = document.createElement('option');
      optDefault.value = '';
      optDefault.textContent = 'Seleccione subcategoría...';
      selectSubcat.appendChild(optDefault);

      if (!catId) {
        selectSubcat.disabled = true;
        selectSubcat.setAttribute('disabled', 'disabled');
        return;
      }

      const filtradas = subcategorias.filter(s => {
        const sCatId = s.categoria && s.categoria.id !== undefined && s.categoria.id !== null
          ? Number(s.categoria.id)
          : (s.categoriaId !== undefined && s.categoriaId !== null ? Number(s.categoriaId) : null);
        return sCatId !== null && sCatId === catId;
      });

      filtradas.forEach(s => {
        const opt = document.createElement('option');
        opt.value = s.id;
        opt.textContent = s.nombre;
        if (subcategoriaPreseleccionadaId && Number(subcategoriaPreseleccionadaId) === Number(s.id)) {
          opt.selected = true;
        }
        selectSubcat.appendChild(opt);
      });

      if (filtradas.length > 0) {
        selectSubcat.disabled = false;
        selectSubcat.removeAttribute('disabled');
      } else {
        selectSubcat.disabled = true;
        selectSubcat.setAttribute('disabled', 'disabled');
      }
    }

    // -------------------------------------------------------------------------
    // RECÁLCULO DE ÍNDICES
    // -------------------------------------------------------------------------
    function reindexarBienes() {
      const bloques = document.querySelectorAll('.bien-block');
      bloques.forEach((bloque, index) => {
        bloque.id = `bien-${index}`;

        // 1. Número visible
        const spanNumero = bloque.querySelector('.bien-number');
        if (spanNumero) spanNumero.textContent = (index + 1);

        // 2. Botón eliminar (mostrar si hay más de 1 bien)
        const btnEliminar = bloque.querySelector('.btn-eliminar-bien');
        if (btnEliminar) {
          btnEliminar.classList.toggle('is-hidden', bloques.length <= 1);
          btnEliminar.setAttribute('aria-label', `Eliminar bien número ${index + 1}`);
        }

        // 3. Reindexar inputs, selects y textareas (omitir radios ya que se reindexan en el paso 4)
        const campos = bloque.querySelectorAll('input:not([type="radio"]), select, textarea');
        campos.forEach(campo => {
          const nameActual = campo.getAttribute('name');
          if (nameActual && nameActual.startsWith('bienes[')) {
            const cierreCorchete = nameActual.indexOf('].');
            if (cierreCorchete !== -1) {
              const propiedad = nameActual.substring(cierreCorchete + 2);
              campo.setAttribute('name', `bienes[${index}].${propiedad}`);

              const oldId = campo.id;
              const newId = `bienes-${index}-${propiedad}`;
              campo.id = newId;

              // Actualizar label asociada
              if (oldId) {
                const label = bloque.querySelector(`label[for="${oldId}"]`);
                if (label) {
                  label.setAttribute('for', newId);
                }
              }
            }
          }
        });

        // 4. Radios de condición (NUEVO / USADO / NO_CALIFICA)
        const radiosCond = bloque.querySelectorAll('input[type="radio"][name*="condicion"]');
        radiosCond.forEach(radio => {
          radio.name = `bienes[${index}].condicion`;
          const val = (radio.value || 'usado').toLowerCase().replace(/_/g, '-');
          const newId = `bienes-${index}-condicion-${val}`;
          radio.id = newId;

          const label = radio.closest('.condicion-radio-option') || bloque.querySelector(`label[for*="condicion-${val}"]`);
          if (label) {
            label.setAttribute('for', newId);
          }
        });

        // 5. Hint y error de vencimiento + aria-describedby
        const inputVenc = bloque.querySelector('.input-vencimiento');
        const hintVenc = bloque.querySelector('.form-hint-caducidad');
        const errVenc = bloque.querySelector('.vencimiento-error-feedback');
        if (inputVenc && hintVenc) {
          const newHintId = `bienes-${index}-vencimiento-hint`;
          hintVenc.id = newHintId;
          let describedBy = newHintId;
          if (errVenc) {
            const newErrId = `bienes-${index}-vencimiento-error`;
            errVenc.id = newErrId;
            if (inputVenc.classList.contains('is-invalid') && !errVenc.classList.contains('is-hidden')) {
              describedBy = newErrId;
            }
          }
          inputVenc.setAttribute('aria-describedby', describedBy);
        }

        // 6. Foto del bien y preview
        const dropzone = bloque.querySelector('.foto-dropzone');
        const fileInput = bloque.querySelector('.input-foto-bien');
        const previewCard = bloque.querySelector('.foto-preview-card');
        const previewImg = bloque.querySelector('.foto-preview-img');
        const previewName = bloque.querySelector('.foto-preview-name');
        const btnQuitar = bloque.querySelector('.btn-quitar-foto');
        const labelFoto = bloque.querySelector('.bien-foto-container .form-label');
        const fotoError = bloque.querySelector('.foto-error-feedback');

        const newFileId = `bienes-${index}-fileFoto`;
        const newFotoErrorId = `bienes-${index}-fotoError`;
        if (fileInput) {
          fileInput.id = newFileId;
          if (fileInput.getAttribute('aria-invalid') === 'true' && fotoError) {
            fileInput.setAttribute('aria-describedby', newFotoErrorId);
          }
        }
        if (dropzone) {
          dropzone.id = `bienes-${index}-dropzone`;
          dropzone.setAttribute('for', newFileId);
        }
        if (labelFoto) labelFoto.setAttribute('for', newFileId);
        if (previewCard) previewCard.id = `bienes-${index}-previewCard`;
        if (previewImg) previewImg.id = `bienes-${index}-previewImg`;
        if (previewName) previewName.id = `bienes-${index}-previewName`;
        if (btnQuitar) btnQuitar.id = `bienes-${index}-btnQuitarFoto`;
        if (fotoError) fotoError.id = newFotoErrorId;
      });
    }

    // -------------------------------------------------------------------------
    // VINCULACIÓN DE EVENTOS EN BLOQUES DE BIEN
    // -------------------------------------------------------------------------
    function vincularEventosBloque(bloque) {
      // Nota: Los cambios en select-categoria-bien son manejados centralmente por delegación en containerBienes

// Selección intuitiva de condición (clic en cualquier parte del botón)
      const opcionesCondicion = bloque.querySelectorAll('.condicion-radio-option');
      opcionesCondicion.forEach(opcion => {
        opcion.addEventListener('click', (e) => {
          const radio = opcion.querySelector('input[type="radio"]');
          if (radio && !radio.disabled && e.target !== radio && !radio.checked) {
            radio.checked = true;
            radio.dispatchEvent(new Event('change', { bubbles: true }));
          }
        });
      });

      // Checkbox perecedero -> habilitar/deshabilitar fecha vencimiento y condición de uso
      const chkPerecedero = bloque.querySelector('.chk-perecedero');
      const inputVencimiento = bloque.querySelector('.input-vencimiento');
      const wrapperVencimiento = bloque.querySelector('.bien-fecha-wrapper');
      const grupoCondicion = bloque.querySelector('.condicion-radio-group');
      const radiosCondicion = bloque.querySelectorAll('input[type="radio"][name*="condicion"]');
      const hintCondicion = bloque.querySelector('.form-hint-condicion');

      if (chkPerecedero && inputVencimiento) {
        function obtenerFechaHoyLocal() {
          const hoy = new Date();
          const anio = hoy.getFullYear();
          const mes = String(hoy.getMonth() + 1).padStart(2, '0');
          const dia = String(hoy.getDate()).padStart(2, '0');
          return `${anio}-${mes}-${dia}`;
        }

        function parsearFechaIso(iso) {
          const match = /^(\d+)-(\d{2})-(\d{2})$/.exec((iso || '').trim());
          if (!match) return null;
          const anio = Number(match[1]);
          const mes = Number(match[2]);
          const dia = Number(match[3]);
          return { anio, utc: Date.UTC(anio, mes - 1, dia) };
        }

        function mostrarErrorVencimiento(mensaje) {
          inputVencimiento.classList.add('is-invalid');
          inputVencimiento.setAttribute('aria-invalid', 'true');
          const errEl = wrapperVencimiento ? wrapperVencimiento.querySelector('.vencimiento-error-feedback') : null;
          const hintEl = wrapperVencimiento ? wrapperVencimiento.querySelector('.form-hint-caducidad') : null;
          if (hintEl) {
            hintEl.classList.add('is-hidden');
          }
          if (errEl) {
            errEl.textContent = mensaje;
            errEl.classList.remove('is-hidden');
            if (errEl.id) inputVencimiento.setAttribute('aria-describedby', errEl.id);
          }
        }

        function limpiarErrorVencimiento() {
          inputVencimiento.classList.remove('is-invalid');
          inputVencimiento.removeAttribute('aria-invalid');
          const errEl = wrapperVencimiento ? wrapperVencimiento.querySelector('.vencimiento-error-feedback') : null;
          const hintEl = wrapperVencimiento ? wrapperVencimiento.querySelector('.form-hint-caducidad') : null;
          if (errEl) {
            errEl.textContent = '';
            errEl.classList.add('is-hidden');
          }
          if (hintEl) {
            hintEl.classList.remove('is-hidden');
            if (hintEl.id) {
              inputVencimiento.setAttribute('aria-describedby', hintEl.id);
            }
          }
        }

        function validarVencimiento() {
          if (inputVencimiento.disabled || !chkPerecedero.checked) {
            limpiarErrorVencimiento();
            return true;
          }
          const valor = (inputVencimiento.value || '').trim();
          if (!valor) {
            limpiarErrorVencimiento();
            return true;
          }
          const fechaIngresada = parsearFechaIso(valor);
          const fechaHoy = parsearFechaIso(obtenerFechaHoyLocal());
          if (fechaIngresada && fechaIngresada.anio > 9999) {
            mostrarErrorVencimiento('Ingresá un año válido de 4 dígitos');
            return false;
          }
          if (fechaIngresada && fechaHoy && fechaIngresada.utc < fechaHoy.utc) {
            mostrarErrorVencimiento('La fecha de vencimiento no puede ser anterior a la fecha actual');
            return false;
          }
          limpiarErrorVencimiento();
          return true;
        }

        function sincronizarEstadoPerecedero() {
          const esPerecedero = chkPerecedero.checked;

          // 1. Fecha de vencimiento
          inputVencimiento.disabled = !esPerecedero;
          const hoy = obtenerFechaHoyLocal();
          if (inputVencimiento.min !== hoy) {
            inputVencimiento.min = hoy;
          }
          if (inputVencimiento.max !== '9999-12-31') {
            inputVencimiento.max = '9999-12-31';
          }
          if (!esPerecedero) {
            inputVencimiento.value = '';
            limpiarErrorVencimiento();
          }
          const hintCaducidad = wrapperVencimiento ? wrapperVencimiento.querySelector('.form-hint-caducidad') : null;
          if (hintCaducidad) {
            hintCaducidad.textContent = esPerecedero
                ? 'Indicá la fecha límite de vencimiento'
                : 'Habilitá "¿Es perecedero?" para ingresar la fecha';
          }

          // 2. Condición de uso
          if (grupoCondicion) {
            grupoCondicion.classList.toggle('is-disabled', esPerecedero);
          }
          radiosCondicion.forEach(radio => {
            radio.disabled = esPerecedero;
            if (esPerecedero) {
              radio.checked = false;
            }
          });
          if (!esPerecedero && radiosCondicion.length > 0) {
            const algunoSeleccionado = Array.from(radiosCondicion).some(r => r.checked);
            if (!algunoSeleccionado) {
              const radioDefault = Array.from(radiosCondicion).find(r => r.value === 'USADO') || radiosCondicion[0];
              if (radioDefault) radioDefault.checked = true;
            }
          }
          if (hintCondicion) {
            hintCondicion.textContent = esPerecedero
                ? 'No aplica condición de uso para bienes perecederos'
                : 'Seleccioná "No califica" si el bien no distingue estado de uso';
          }
        }

        chkPerecedero.addEventListener('change', sincronizarEstadoPerecedero);
        inputVencimiento.addEventListener('blur', validarVencimiento);
        inputVencimiento.addEventListener('validar-vencimiento', validarVencimiento);
        inputVencimiento.addEventListener('input', () => {
          if (!inputVencimiento.classList.contains('is-invalid')) return;
          const valor = (inputVencimiento.value || '').trim();
          if (!valor) {
            limpiarErrorVencimiento();
            return;
          }
          const fechaIngresada = parsearFechaIso(valor);
          const fechaHoy = parsearFechaIso(obtenerFechaHoyLocal());
          if (fechaIngresada && fechaHoy && fechaIngresada.anio <= 9999 && fechaIngresada.utc >= fechaHoy.utc) {
            limpiarErrorVencimiento();
          }
        });
        sincronizarEstadoPerecedero();
      }

      // Botón eliminar este bien
      const btnEliminar = bloque.querySelector('.btn-eliminar-bien');
      if (btnEliminar) {
        btnEliminar.addEventListener('click', () => {
          const todosLosBloques = document.querySelectorAll('.bien-block');
          if (todosLosBloques.length <= 1) return;

          bloque.remove();
          reindexarBienes();

          const btnAdd = document.getElementById('btn-add-bien');
          if (btnAdd) btnAdd.focus();
        });
      }

      // Carga, compresión/redimensionamiento y previsualización de foto del bien
      const MAX_IMAGE_BYTES = 5 * 1024 * 1024; // 5 MB
      const MAX_INPUT_BYTES = 25 * 1024 * 1024; // 25 MB tamaño inicial aceptado para compresión
      const MIME_PERMITIDOS = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];
      const MAX_DIMENSION = 1600; // Ancho/alto máximo en píxeles
      const CALIDAD_COMPRESION = 0.82;

      const inputFoto = bloque.querySelector('.input-foto-bien');
      const dropzoneFoto = bloque.querySelector('.foto-dropzone');
      const cardPreview = bloque.querySelector('.foto-preview-card');
      const imgPreview = bloque.querySelector('.foto-preview-img');
      const namePreview = bloque.querySelector('.foto-preview-name');
      const sizePreview = bloque.querySelector('.foto-preview-size');
      const btnQuitarFoto = bloque.querySelector('.btn-quitar-foto');
      const hiddenUrlFoto = bloque.querySelector('.hidden-url-foto');
      const fotoError = bloque.querySelector('.foto-error-feedback');
      let previewObjectUrl = null;

      function revocarPreviewUrl() {
        if (previewObjectUrl) {
          URL.revokeObjectURL(previewObjectUrl);
          previewObjectUrl = null;
        }
      }

      function limpiarErrorFoto() {
        if (fotoError) {
          fotoError.textContent = '';
          fotoError.classList.add('is-hidden');
        }
        if (inputFoto) {
          inputFoto.removeAttribute('aria-invalid');
          inputFoto.removeAttribute('aria-describedby');
        }
      }

      function mostrarErrorFoto(mensaje) {
        if (fotoError) {
          fotoError.textContent = mensaje;
          fotoError.classList.remove('is-hidden');
        }
        if (inputFoto) {
          inputFoto.setAttribute('aria-invalid', 'true');
          if (fotoError && fotoError.id) {
            inputFoto.setAttribute('aria-describedby', fotoError.id);
          }
        }
      }

      function resetearPreviewFoto() {
        revocarPreviewUrl();
        if (inputFoto) inputFoto.value = '';
        if (hiddenUrlFoto) hiddenUrlFoto.value = '';
        if (imgPreview) imgPreview.src = '';
        if (cardPreview) cardPreview.classList.add('is-hidden');
        if (dropzoneFoto) dropzoneFoto.classList.remove('is-hidden');
      }

      function comprimirYRedimensionar(file, onExito, onError) {
        const tipoValido = MIME_PERMITIDOS.includes((file.type || '').toLowerCase()) ||
          (file.type === '' && /\.(jpe?g|png|webp)$/i.test(file.name));
        if (!tipoValido) {
          onError('Formato de imagen no válido. Subí un archivo JPG, PNG o WebP.');
          return;
        }

        if (file.size > MAX_INPUT_BYTES) {
          onError('La imagen supera el tamaño máximo inicial de 25 MB. Elegí un archivo más liviano.');
          return;
        }

        const urlTemporal = URL.createObjectURL(file);
        const img = new Image();

        img.onload = function () {
          URL.revokeObjectURL(urlTemporal);
          try {
            let width = img.naturalWidth || img.width;
            let height = img.naturalHeight || img.height;

            if (!width || !height) {
              if (file.size <= MAX_IMAGE_BYTES) {
                onExito(file, file.size);
              } else {
                onError('No se pudieron leer las dimensiones de la imagen.');
              }
              return;
            }

            // Redimensionar proporcionalmente si supera la dimensión máxima
            if (width > MAX_DIMENSION || height > MAX_DIMENSION) {
              if (width > height) {
                height = Math.round((height * MAX_DIMENSION) / width);
                width = MAX_DIMENSION;
              } else {
                width = Math.round((width * MAX_DIMENSION) / height);
                height = MAX_DIMENSION;
              }
            }

            const canvas = document.createElement('canvas');
            canvas.width = width;
            canvas.height = height;
            const ctx = canvas.getContext('2d');
            ctx.drawImage(img, 0, 0, width, height);

            canvas.toBlob(function (blob) {
              if (!blob) {
                if (file.size <= MAX_IMAGE_BYTES) {
                  onExito(file, file.size);
                } else {
                  onError('Error al comprimir la imagen.');
                }
                return;
              }

              const nombreBase = file.name.replace(/\.[^/.]+$/, '');
              const archivoFinal = new File([blob], `${nombreBase}.jpg`, {
                type: 'image/jpeg',
                lastModified: Date.now()
              });

              if (archivoFinal.size > MAX_IMAGE_BYTES) {
                onError('Incluso comprimida, la imagen supera los 5 MB permitidos.');
                return;
              }

              onExito(archivoFinal, file.size);
            }, 'image/jpeg', CALIDAD_COMPRESION);
          } catch (e) {
            console.error('Error al redimensionar en canvas:', e);
            if (file.size <= MAX_IMAGE_BYTES) {
              onExito(file, file.size);
            } else {
              onError('Ocurrió un error al procesar la imagen.');
            }
          }
        };

        img.onerror = function () {
          URL.revokeObjectURL(urlTemporal);
          onError('El archivo seleccionado no es una imagen válida o está dañado.');
        };

        img.src = urlTemporal;
      }

      function aplicarArchivoSeleccionado(file) {
        limpiarErrorFoto();

        if (sizePreview && file.size > 1024 * 1024) {
          sizePreview.textContent = 'Optimizando imagen...';
        }

        comprimirYRedimensionar(file, function (archivoOptimizado, tamanioOriginal) {
          try {
            const dt = new DataTransfer();
            dt.items.add(archivoOptimizado);
            inputFoto.files = dt.files;
          } catch (e) {
            console.warn('DataTransfer no soportado, se mantiene selección por defecto:', e);
          }

          revocarPreviewUrl();
          previewObjectUrl = URL.createObjectURL(archivoOptimizado);

          if (hiddenUrlFoto) hiddenUrlFoto.value = '';
          if (imgPreview) imgPreview.src = previewObjectUrl;
          if (namePreview) namePreview.textContent = archivoOptimizado.name;
          if (sizePreview) {
            const sizeKb = Math.round(archivoOptimizado.size / 1024);
            const origKb = Math.round(tamanioOriginal / 1024);
            if (origKb > sizeKb + 50) {
              const textoOrig = origKb >= 1024 ? `${(origKb / 1024).toFixed(1)} MB` : `${origKb} KB`;
              sizePreview.textContent = `${sizeKb} KB (optimizado de ${textoOrig}) — Listo para registrar`;
            } else {
              sizePreview.textContent = `${sizeKb} KB — Listo para registrar`;
            }
          }
          if (dropzoneFoto) dropzoneFoto.classList.add('is-hidden');
          if (cardPreview) cardPreview.classList.remove('is-hidden');
        }, function (mensajeError) {
          resetearPreviewFoto();
          mostrarErrorFoto(mensajeError);
        });
      }

      if (inputFoto) {
        inputFoto.addEventListener('change', function () {
          const file = this.files && this.files[0];
          if (!file) return;
          aplicarArchivoSeleccionado(file);
        });
      }

      if (dropzoneFoto) {
        ['dragenter', 'dragover'].forEach(evt => {
          dropzoneFoto.addEventListener(evt, (e) => {
            e.preventDefault();
            e.stopPropagation();
            dropzoneFoto.classList.add('is-dragover');
          });
        });

        ['dragleave', 'drop'].forEach(evt => {
          dropzoneFoto.addEventListener(evt, (e) => {
            e.preventDefault();
            e.stopPropagation();
            dropzoneFoto.classList.remove('is-dragover');
          });
        });

        dropzoneFoto.addEventListener('drop', (e) => {
          const dt = e.dataTransfer;
          const file = dt && dt.files && dt.files[0];
          if (!file) return;
          aplicarArchivoSeleccionado(file);
        });
      }

      if (btnQuitarFoto) {
        btnQuitarFoto.addEventListener('click', function () {
          limpiarErrorFoto();
          resetearPreviewFoto();
        });
      }
    }

    // -------------------------------------------------------------------------
    // AGREGAR OTRO BIEN
    // -------------------------------------------------------------------------
    const btnAddBien = document.getElementById('btn-add-bien');
    const containerBienes = document.getElementById('bienes-container');

    if (btnAddBien && containerBienes) {
      btnAddBien.addEventListener('click', () => {
        const primerBloque = containerBienes.querySelector('.bien-block');
        if (!primerBloque) return;

        const nuevoBloque = primerBloque.cloneNode(true);

        nuevoBloque.querySelectorAll('.is-invalid').forEach(el => el.classList.remove('is-invalid'));
        nuevoBloque.querySelectorAll('.invalid-feedback:not(.foto-error-feedback):not(.vencimiento-error-feedback)').forEach(el => el.remove());
        const nuevoVencError = nuevoBloque.querySelector('.vencimiento-error-feedback');
        if (nuevoVencError) {
          nuevoVencError.textContent = '';
          nuevoVencError.classList.add('is-hidden');
        }
        const nuevoHintVenc = nuevoBloque.querySelector('.form-hint-caducidad');
        if (nuevoHintVenc) {
          nuevoHintVenc.classList.remove('is-hidden');
        }
        const nuevoFotoError = nuevoBloque.querySelector('.foto-error-feedback');
        if (nuevoFotoError) {
          nuevoFotoError.textContent = '';
          nuevoFotoError.classList.add('is-hidden');
        }
        const nuevoInputFoto = nuevoBloque.querySelector('.input-foto-bien');
        if (nuevoInputFoto) {
          nuevoInputFoto.removeAttribute('aria-invalid');
          nuevoInputFoto.removeAttribute('aria-describedby');
        }

        const nuevoIndice = containerBienes.querySelectorAll('.bien-block').length;

        nuevoBloque.querySelectorAll('input').forEach(input => {
          if (input.type === 'radio') {
            if (input.name && input.name.includes('condicion')) {
              input.name = `bienes[${nuevoIndice}].condicion`;
            }
            input.checked = input.value === 'USADO'; // Usado por defecto
          } else if (input.type === 'checkbox') {
            input.checked = false;
          } else if (input.type === 'file') {
            input.value = '';
          } else if (input.name && input.name.includes('cantidad')) {
            input.value = '1';
          } else if (input.name && (input.name.includes('largo') || input.name.includes('ancho') || input.name.includes('altura'))) {
            input.value = '10.0';
          } else if (input.name && input.name.includes('peso')) {
            input.value = '1.0';
          } else {
            input.value = ''; // Descripción, urlFoto, fecha, etc.
          }
        });

        const selectCat = nuevoBloque.querySelector('.select-categoria-bien');
        const selectSub = nuevoBloque.querySelector('.select-subcategoria-bien');
        if (selectCat) selectCat.value = '';
        if (selectSub) {
          selectSub.innerHTML = '<option value="">Seleccione subcategoría...</option>';
          selectSub.disabled = true;
          selectSub.removeAttribute('data-selected-subcategoria');
        }

        const dropzone = nuevoBloque.querySelector('.foto-dropzone');
        const previewCard = nuevoBloque.querySelector('.foto-preview-card');
        const previewImg = nuevoBloque.querySelector('.foto-preview-img');
        const previewName = nuevoBloque.querySelector('.foto-preview-name');
        if (dropzone) dropzone.classList.remove('is-hidden');
        if (previewCard) previewCard.classList.add('is-hidden');
        if (previewImg) previewImg.src = '';
        if (previewName) previewName.textContent = 'Fotografía adjunta';

        const inputFecha = nuevoBloque.querySelector('.input-vencimiento');
        if (inputFecha) inputFecha.disabled = true;

        containerBienes.appendChild(nuevoBloque);
        vincularEventosBloque(nuevoBloque);
        reindexarBienes();

        if (selectCat) selectCat.focus();
      });

      // Delegación reactiva de eventos para cambios de categoría en cualquier bien
      containerBienes.addEventListener('change', (e) => {
        if (e.target && e.target.classList && e.target.classList.contains('select-categoria-bien')) {
          const bloque = e.target.closest('.bien-block');
          if (bloque) {
            actualizarSubcategoriasEnBloque(bloque);
          }
        }
      });
    }

    // -------------------------------------------------------------------------
    // ENVÍO INVOLUNTARIO POR ENTER
    // -------------------------------------------------------------------------
    const formDonacion = document.getElementById('form-donacion');
    if (formDonacion) {
      formDonacion.addEventListener('submit', (e) => {
        let primerVencInvalido = null;
        formDonacion.querySelectorAll('.input-vencimiento:not(:disabled)').forEach(input => {
          input.dispatchEvent(new Event('validar-vencimiento'));
          if (input.classList.contains('is-invalid') && !primerVencInvalido) {
            primerVencInvalido = input;
          }
        });
        if (primerVencInvalido) {
          e.preventDefault();
          primerVencInvalido.focus();
        }
      });

      formDonacion.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
          // Permitir enter en textareas o botón de submit
          if (e.target.tagName === 'TEXTAREA' || e.target.type === 'submit') {
            return;
          }
          // Si el usuario está parado en el input de búsqueda de donantes, ejecutar búsqueda
          if (e.target.id === 'buscar-donante') {
            e.preventDefault();
            clearTimeout(searchDebounceTimer);
            ejecutarBusquedaDonantes();
            return;
          }
          // En cualquier otro campo regular (texto, número, selects), evitar el envío accidental
          e.preventDefault();
        }
      });

      // Validación previa al envío para evitar errores de tamaño 413
      formDonacion.addEventListener('submit', (e) => {
        const fileInputs = formDonacion.querySelectorAll('.input-foto-bien');
        let totalBytes = 0;
        let tieneArchivoInvalido = false;

        fileInputs.forEach(input => {
          if (input.files && input.files[0]) {
            const f = input.files[0];
            totalBytes += f.size;
            if (f.size > 5 * 1024 * 1024) {
              tieneArchivoInvalido = true;
              const bloque = input.closest('.bien-block');
              if (bloque) {
                const fotoError = bloque.querySelector('.foto-error-feedback');
                if (fotoError) {
                  fotoError.textContent = 'La imagen supera los 5 MB permitidos.';
                  fotoError.classList.remove('is-hidden');
                }
              }
            }
          }
        });

        if (tieneArchivoInvalido) {
          e.preventDefault();
          alert('Una o más fotografías superan el tamaño máximo permitido de 5 MB.');
          return;
        }

        if (totalBytes > 80 * 1024 * 1024) {
          e.preventDefault();
          alert('El tamaño total de las imágenes adjuntas supera los 80 MB permitidos en un solo envío. Por favor, reduzca la cantidad de fotos o use imágenes más livianas.');
          return;
        }
      });
    }

    // Inicializar bloques presentes en el HTML al cargar la página
    document.querySelectorAll('.bien-block').forEach(bloque => {
      vincularEventosBloque(bloque);

      // Si el bloque ya traía categoría seleccionada del servidor, poblar subcategorías
      const selectCat = bloque.querySelector('.select-categoria-bien');
      const selectSubcat = bloque.querySelector('.select-subcategoria-bien');
      const subcatSeleccionada = selectSubcat ? selectSubcat.getAttribute('data-selected-subcategoria') : null;

      if (selectCat && selectCat.value) {
        actualizarSubcategoriasEnBloque(bloque, subcatSeleccionada);
      }
    });

    reindexarBienes();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', inicializarRegistroDonacion);
  } else {
    inicializarRegistroDonacion();
  }
})();
