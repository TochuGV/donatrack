import { UICore } from '../../core/ui-core.js';

/**
 - Lógica específica de la vista de Asignaciones de Donaciones.
 - Responsabilidades:
 -  1. Procesamiento de sugerencias del algoritmo renderizadas por Thymeleaf en el almacén del DOM.
 -  2. Renderizado dinámico de tarjetas de recomendación del algoritmo (#1 Principal, Alternativas).
 -  3. Consulta a la API para búsqueda y selección de entidades compatibles manuales.
 -  4. Flujo de confirmación de asignación con integración a window.UICore y llamada al BFF.
 -  5. Paginación y filtrado de la tabla de donaciones en depósito.
 */

(function () {
  'use strict';

  function inicializarAsignaciones() {
    // -------------------------------------------------------------------------
    // CARGA DE CANDIDATOS CALCULADOS POR EL ALGORITMO
    // -------------------------------------------------------------------------
    const candidatosDelDia = [];
    const contenedorAlmacen = document.getElementById('almacen-candidatos-algoritmo');
    if (contenedorAlmacen) {
      contenedorAlmacen.querySelectorAll('.item-donacion-candidata').forEach(elDonacion => {
        const idDonacion = elDonacion.dataset.idDonacion;
        const ranking = [];

        elDonacion.querySelectorAll('.item-ranking').forEach(elRanking => {
          const algoritmoOrigen = elRanking.dataset.algoritmo;
          const candidatos = [];

          elRanking.querySelectorAll('.item-candidato').forEach(elCand => {
            candidatos.push({
              idNecesidad: elCand.dataset.idNecesidad,
              nombreEntidadBeneficiaria: elCand.dataset.entidad,
              puntaje: elCand.dataset.puntaje ? parseFloat(elCand.dataset.puntaje) : null
            });
          });

          ranking.push({
            algoritmoOrigen: algoritmoOrigen,
            candidatos: candidatos
          });
        });

        candidatosDelDia.push({
          idDonacion: idDonacion,
          ranking: ranking
        });
      });
    }

    // -------------------------------------------------------------------------
    // REFERENCIAS A ELEMENTOS DE INTERFAZ
    // -------------------------------------------------------------------------
    const vistaListado = document.getElementById('vista-listado');
    const vistaAsignar = document.getElementById('vista-asignar');
    const btnVolver = document.getElementById('btn-volver-listado');
    const modalConfirmacion = document.getElementById('modal-confirmacion');
    const btnAceptarAsignacion = document.getElementById('btn-aceptar-asignacion');

    // Elementos del Hero de asignación
    const heroTagId = document.getElementById('hero-tag-id');
    const heroTagCategoria = document.getElementById('hero-tag-categoria');
    const heroDonacionTitulo = document.getElementById('hero-donacion-titulo');
    const heroDonacionSubtitulo = document.getElementById('hero-donacion-subtitulo');
    const heroValCantidad = document.getElementById('hero-val-cantidad');
    const heroBadgeCorrida = document.getElementById('hero-badge-corrida');
    const contenedorSugerencias = document.getElementById('contenedor-sugerencias');
    const avisoSinCorrida = document.getElementById('aviso-sin-corrida');
    const tagAlgoritmoEstado = document.getElementById('tag-algoritmo-estado');

    // Elementos del Modal de confirmación
    const modalConfDonacion = document.getElementById('modal-conf-donacion');
    const modalConfEntidad = document.getElementById('modal-conf-entidad');
    const modalConfNecesidad = document.getElementById('modal-conf-necesidad');
    const modalConfMetodo = document.getElementById('modal-conf-metodo');

    let donacionActiva = null;
    let necesidadSeleccionada = null;
    let ultimoTriggerDonacion = null;

    // -------------------------------------------------------------------------
    // RENDERIZADO DINÁMICO DE RECOMENDACIONES DEL ALGORITMO
    // -------------------------------------------------------------------------
    function traducirCriterio(algoritmoOrigen) {
      if (!algoritmoOrigen) return 'Coincidencia calculada por el sistema.';
      const nombre = algoritmoOrigen.toLowerCase();
      if (nombre.includes('combinación') || nombre.includes('combinacion')) {
        return 'Consenso: coincide con la necesidad activa de la entidad y tiene prioridad por entregas.';
      }
      if (nombre.includes('semántica') || nombre.includes('semantica')) {
        return 'Afinidad directa con los bienes solicitados por la entidad.';
      }
      if (nombre.includes('prioridad')) {
        return 'Alta prioridad de atención por menor frecuencia de donaciones recibidas.';
      }
      return `Calculado mediante ${algoritmoOrigen}.`;
    }

    function renderizarRecomendaciones(idDonacion, mapaNecesidades = new Map()) {
      if (!contenedorSugerencias) return;
      contenedorSugerencias.innerHTML = '';

      const idBuscado = String(idDonacion);
      const resultadoDonacion = candidatosDelDia.find(c =>
          String(c.idDonacion) === idBuscado ||
          String(c.id) === idBuscado ||
          String(c.idCandidatoAsignacion) === idBuscado
      );

      if (!resultadoDonacion || !resultadoDonacion.ranking || resultadoDonacion.ranking.length === 0) {
        contenedorSugerencias.style.display = 'none';
        if (avisoSinCorrida) avisoSinCorrida.style.display = 'flex';
        if (tagAlgoritmoEstado) tagAlgoritmoEstado.textContent = 'Sin coincidencias';
        if (heroBadgeCorrida) {
          heroBadgeCorrida.className = 'badge badge-info';
          heroBadgeCorrida.textContent = 'Asignación manual';
        }
        return;
      }

      // Consolidar candidatos evitando duplicados de necesidades
      const candidatosTotales = [];
      const seenNecesidades = new Set();

      if (Array.isArray(resultadoDonacion.ranking)) {
        resultadoDonacion.ranking.forEach(r => {
          const listaCandidatos = r.candidatos || r.ranking || [];
          if (Array.isArray(listaCandidatos)) {
            listaCandidatos.forEach(cand => {
              const idNec = String(cand.idNecesidad || cand.id || '');
              if (idNec && !seenNecesidades.has(idNec)) {
                seenNecesidades.add(idNec);
                const detalleNec = mapaNecesidades.get(idNec);
                candidatosTotales.push({
                  idNecesidad: idNec,
                  nombreEntidad: cand.nombreEntidadBeneficiaria || cand.nombreEntidad || cand.razonSocial || 'Entidad Beneficiaria',
                  algoritmoOrigen: r.algoritmoOrigen || r.origen || 'Algoritmo de Asignación',
                  puntaje: cand.puntaje,
                  descripcion: detalleNec?.descripcion || ''
                });
              }
            });
          }
        });
      }

      if (candidatosTotales.length === 0) {
        contenedorSugerencias.style.display = 'none';
        if (avisoSinCorrida) avisoSinCorrida.style.display = 'flex';
        if (tagAlgoritmoEstado) tagAlgoritmoEstado.textContent = 'Sin coincidencias';
        if (heroBadgeCorrida) {
          heroBadgeCorrida.className = 'badge badge-info';
          heroBadgeCorrida.textContent = 'Asignación manual';
        }
        return;
      }

      contenedorSugerencias.style.display = 'flex';
      if (avisoSinCorrida) avisoSinCorrida.style.display = 'none';
      if (tagAlgoritmoEstado) tagAlgoritmoEstado.textContent = `${candidatosTotales.length} opción(es) disponible(s)`;
      if (heroBadgeCorrida) {
        heroBadgeCorrida.className = 'badge badge-success';
        heroBadgeCorrida.textContent = 'Recomendaciones Disponibles';
      }

      // Crear las tarjetas de recomendación
      candidatosTotales.forEach((cand, index) => {
        const esTop = index === 0;
        const card = document.createElement('article');
        card.className = esTop ? 'recommendation-card recommendation-card--top' : 'recommendation-card';

        const badgeHtml = esTop
            ? `<span class="recommendation-badge-top">#1 Opción Recomendada</span>`
            : `<span class="recommendation-badge-alt">Alternativa #${index + 1}</span>`;

        const btnClase = esTop ? 'btn btn-primary' : 'btn btn-outline';
        const btnTexto = esTop ? `Asignar a ${cand.nombreEntidad}` : `Elegir esta opción`;
        const subtituloNec = cand.descripcion
            ? `Nec. #${cand.idNecesidad} · ${cand.descripcion}`
            : `Nec. #${cand.idNecesidad}`;

        card.innerHTML = `
          <div class="recommendation-card-header">
            <div>
              <strong class="recommendation-entity-name">${cand.nombreEntidad}</strong>
              <span style="display: block; font-size: 0.78rem; color: var(--text-secondary); margin-top: 2px;">${subtituloNec}</span>
            </div>
            ${badgeHtml}
          </div>

          <div class="recommendation-reason-box">
            <span class="recommendation-reason-label">Criterio del Algoritmo</span>
            <p class="recommendation-reason-text">${traducirCriterio(cand.algoritmoOrigen)}</p>
          </div>

          <div class="recommendation-card-footer">
            <span class="badge ${esTop ? 'badge-success' : 'badge-info'}">${cand.algoritmoOrigen || 'Algoritmo'}</span>
            <button type="button" class="${btnClase} btn-asignar-sugerencia"
                    data-entidad="${cand.nombreEntidad}"
                    data-id-necesidad="${cand.idNecesidad}"
                    data-metodo="${esTop ? 'Recomendación Principal #1' : 'Alternativa #' + (index + 1)}">
              ${btnTexto}
            </button>
          </div>
        `;

        contenedorSugerencias.appendChild(card);
      });
    }
    // -------------------------------------------------------------------------
    // CANDIDATOS MANUALES COMPATIBLES (LLAMADA A LA API)
    // -------------------------------------------------------------------------
    function cargarCandidatosManuales(idDonacion, subcategoriaDonacion) {
      const contenedor = document.getElementById('lista-entidades-manual');
      if (!contenedor) return;

      const itemCargando = document.getElementById('item-cargando-candidatos');
      const itemSinCompatibles = document.getElementById('item-sin-entidades-compatibles');
      const itemSinFiltro = document.getElementById('item-sin-coincidencias-filtro');
      const textoSubcatVacia = document.getElementById('texto-subcat-vacia');
      const inputFiltro = document.getElementById('filtro-entidades-manual');

      if (inputFiltro) inputFiltro.value = '';
      if (itemSinFiltro) itemSinFiltro.style.display = 'none';
      if (itemSinCompatibles) itemSinCompatibles.style.display = 'none';

      // Limpiar tarjetas previas
      contenedor.querySelectorAll('.entidad-search-item:not(#item-cargando-candidatos):not(#item-sin-entidades-compatibles):not(#item-sin-coincidencias-filtro)').forEach(el => el.remove());

      if (itemCargando) itemCargando.style.display = 'flex';

      fetch(`/admin/asignaciones/donaciones/${idDonacion}/candidatos`)
          .then(res => {
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            return res.json();
          })
          .then(candidatos => {
            if (itemCargando) itemCargando.style.display = 'none';

            const mapaNecesidades = new Map();
            (candidatos || []).forEach(entidad => {
              (entidad.necesidades || []).forEach(nec => {
                mapaNecesidades.set(String(nec.id), nec);
              });
            });
            renderizarRecomendaciones(idDonacion, mapaNecesidades);

            if (!candidatos || candidatos.length === 0) {
              if (itemSinCompatibles) {
                if (textoSubcatVacia) textoSubcatVacia.textContent = subcategoriaDonacion ? `"${subcategoriaDonacion}"` : 'este bien';
                itemSinCompatibles.style.display = 'flex';
              }
              return;
            }

            candidatos.forEach(entidad => {
              const li = document.createElement('li');
              li.className = 'entidad-search-item is-compatible';
              li.dataset.idEntidad = entidad.id;
              li.dataset.nombre = entidad.razonSocial;

              const infoBlock = document.createElement('div');
              infoBlock.className = 'entidad-info-block';
              infoBlock.style.flex = '1';

              const strong = document.createElement('strong');
              strong.textContent = entidad.razonSocial;
              infoBlock.appendChild(strong);

              const spanDir = document.createElement('span');
              spanDir.textContent = entidad.direccion || 'Entidad registrada';
              infoBlock.appendChild(spanDir);

              const slotNec = document.createElement('div');
              slotNec.className = 'entidad-necesidad-slot';
              slotNec.style.marginTop = '4px';

              const actionBlock = document.createElement('div');
              actionBlock.className = 'entidad-action-slot';
              actionBlock.style.marginLeft = 'var(--space-2)';
              actionBlock.style.display = 'flex';
              actionBlock.style.alignItems = 'center';

              const btn = document.createElement('button');
              btn.type = 'button';
              btn.className = 'btn btn-primary btn-asignar-manual';
              btn.style.minHeight = '36px';
              btn.style.fontSize = '0.85rem';
              btn.textContent = 'Asignar';
              btn.dataset.entidad = entidad.razonSocial;

              const necesidades = entidad.necesidades || [];

              if (necesidades.length === 1) {
                const nec = necesidades[0];
                const desc = nec.descripcion ? ` · <em>${nec.descripcion}</em>` : '';
                slotNec.innerHTML = `
                <div style="display: flex; flex-direction: column; gap: 2px;">
                  <span class="badge badge-success" style="font-size: 0.72rem; align-self: flex-start;">
                    ✓ Nec. #${nec.id} · ${nec.subcategoria || subcategoriaDonacion}
                  </span>
                  <span style="font-size: 0.76rem; color: var(--text-secondary);">
                    Progreso: <strong>${nec.cantidadProgreso}/${nec.cantidadObjetivo}</strong>${desc}
                  </span>
                </div>
              `;
                btn.title = `Asignar a necesidad #${nec.id}`;
                btn.dataset.idNecesidad = nec.id;
                btn.dataset.subcategoria = nec.subcategoria;
              } else if (necesidades.length > 1) {
                const wrapper = document.createElement('div');
                wrapper.style.display = 'flex';
                wrapper.style.flexDirection = 'column';
                wrapper.style.gap = '4px';

                wrapper.innerHTML = `
                <span class="badge badge-success" style="font-size: 0.72rem;">
                  ✓ ${necesidades.length} solicitudes activas de ${subcategoriaDonacion}
                </span>
              `;

                const select = document.createElement('select');
                select.className = 'select-necesidad-manual';
                select.style.fontSize = '0.78rem';
                select.style.padding = '3px 6px';
                select.style.borderRadius = 'var(--radius-sm)';
                select.style.border = '1px solid var(--border-color)';
                select.style.background = 'var(--bg-elevated)';
                select.style.color = 'var(--text-primary)';
                select.style.maxWidth = '100%';
                select.setAttribute('aria-label', 'Seleccionar necesidad a cubrir');

                necesidades.forEach(nec => {
                  const opt = document.createElement('option');
                  opt.value = nec.id;
                  const desc = nec.descripcion ? ` · ${nec.descripcion}` : '';
                  opt.textContent = `Nec. #${nec.id} (${nec.cantidadProgreso}/${nec.cantidadObjetivo})${desc}`;
                  select.appendChild(opt);
                });

                select.addEventListener('change', () => {
                  btn.dataset.idNecesidad = select.value;
                });

                wrapper.appendChild(select);
                slotNec.appendChild(wrapper);

                btn.dataset.idNecesidad = necesidades[0].id;
                btn.dataset.subcategoria = subcategoriaDonacion;
              }

              actionBlock.appendChild(btn);
              infoBlock.appendChild(slotNec);
              li.appendChild(infoBlock);
              li.appendChild(actionBlock);

              contenedor.insertBefore(li, itemSinCompatibles);
            });
          })
          .catch(err => {
            console.error('Error al cargar candidatos de la donación:', err);
            if (itemCargando) itemCargando.style.display = 'none';
            if (itemSinCompatibles) {
              if (textoSubcatVacia) textoSubcatVacia.textContent = 'error de conexión al consultar candidatos';
              itemSinCompatibles.style.display = 'flex';
            }
            if (window.DonaTrackUI && typeof window.DonaTrackUI.Toast?.show === 'function') {
              window.DonaTrackUI.Toast.show('No se pudieron obtener las entidades candidatas porque el servidor está caído. Vuelva a intentarlo más tarde.', 'error');
            }
          });
    }
    // -------------------------------------------------------------------------
    // NAVEGACIÓN ENTRE VISTAS (TABLA <-> ASIGNAR)
    // -------------------------------------------------------------------------
    function mostrarVistaAsignar(datos) {
      donacionActiva = datos;
      if (heroTagId) heroTagId.textContent = `#DS-${datos.id}`;
      if (heroTagCategoria) heroTagCategoria.textContent = datos.categoria || 'Donación';
      if (heroDonacionTitulo) heroDonacionTitulo.textContent = `Asignando Donación #DS-${datos.id}`;
      if (heroDonacionSubtitulo) heroDonacionSubtitulo.textContent = `Registrada el ${datos.fecha || 'Reciente'}`;
      if (heroValCantidad) heroValCantidad.textContent = datos.cantidad || '-';

      renderizarRecomendaciones(datos.id);
      cargarCandidatosManuales(datos.id, datos.subcategoria);

      if (vistaListado) vistaListado.classList.add('is-hidden');
      if (vistaAsignar) vistaAsignar.classList.add('is-active');
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    function mostrarVistaListado() {
      if (vistaAsignar) vistaAsignar.classList.remove('is-active');
      if (vistaListado) vistaListado.classList.remove('is-hidden');
      if (ultimoTriggerDonacion) {
        ultimoTriggerDonacion.focus();
      }
    }

    document.querySelectorAll('.btn-accion-asignar').forEach(btn => {
      btn.addEventListener('click', () => {
        ultimoTriggerDonacion = btn;
        mostrarVistaAsignar({
          id: btn.dataset.id || '1',
          titulo: btn.dataset.titulo || 'Donación seleccionada',
          categoria: btn.dataset.categoria || 'General',
          subcategoria: btn.dataset.subcategoria || '',
          cantidad: btn.dataset.cantidad || '1 Lote',
          fecha: btn.dataset.fecha || 'Reciente',
          tieneCorrida: btn.dataset.tieneCorrida
        });
        if (btnVolver) {
          btnVolver.focus();
        }
      });
    });

    if (btnVolver) {
      btnVolver.addEventListener('click', (e) => {
        e.preventDefault();
        mostrarVistaListado();
      });
    }

    // Escape para volver al listado si la vista de asignación está activa y no hay modales abiertos
    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        const modalActivo = UICore.obtenerModalActivo();
        if (!modalActivo && vistaAsignar && vistaAsignar.classList.contains('is-active')) {
          e.preventDefault();
          mostrarVistaListado();
        }
      }
    });

    // -------------------------------------------------------------------------
    // MODAL DE CONFIRMACIÓN Y LLAMADA A LA API DE ASIGNACIÓN
    // -------------------------------------------------------------------------
    function abrirConfirmacion(entidad, idNecesidad, metodo, triggerEl) {
      if (!donacionActiva || !idNecesidad) return;
      necesidadSeleccionada = idNecesidad;
      if (modalConfDonacion) modalConfDonacion.textContent = `#DS-${donacionActiva.id} (${donacionActiva.categoria || donacionActiva.titulo || ''})`;
      if (modalConfEntidad) modalConfEntidad.textContent = entidad ? `${entidad} (Nec. #${idNecesidad})` : '-';
      if (modalConfMetodo) modalConfMetodo.textContent = metodo || 'Asignación';

      if (UICore.abrirModal) {
        UICore.abrirModal(modalConfirmacion, triggerEl);
      } else if (modalConfirmacion) {
        modalConfirmacion.classList.add('is-active');
        modalConfirmacion.classList.remove('is-closed');
      }
    }

    function cerrarConfirmacion() {
      if (UICore.cerrarModal) {
        UICore.cerrarModal(modalConfirmacion);
      } else if (modalConfirmacion) {
        modalConfirmacion.classList.remove('is-active');
        modalConfirmacion.classList.add('is-closed');
      }
    }

    // Delegación de eventos para botones de asignación
    document.addEventListener('click', (e) => {
      const btnSugerencia = e.target.closest('.btn-asignar-sugerencia');
      if (btnSugerencia) {
        const entidad = btnSugerencia.dataset.entidad;
        const idNec = btnSugerencia.dataset.idNecesidad;
        const metodo = btnSugerencia.dataset.metodo;
        abrirConfirmacion(entidad, idNec, metodo, btnSugerencia);
        return;
      }

      const btnManual = e.target.closest('.btn-asignar-manual');
      if (btnManual) {
        if (btnManual.disabled) return;
        const entidad = btnManual.dataset.entidad;
        const idNec = btnManual.dataset.idNecesidad;
        /*if (!idNec) {
          alert('Esta entidad no posee una necesidad activa compatible con la donación seleccionada.');
          return;
        }*/ //Seria incorrecto un alert para esto.
        abrirConfirmacion(entidad, idNec, 'Asignación Manual Directa', btnManual);
      }
    });

    // Confirmar Asignación definitiva llamando al endpoint POST del BFF
    if (btnAceptarAsignacion) {
      /*btnAceptarAsignacion.addEventListener('click', () => {
        if (!donacionActiva || !necesidadSeleccionada) {
          alert('Error: Debe seleccionar una donación y una entidad destino válida.');
          return;
        }
        btnAceptarAsignacion.textContent = 'Asignando...';
        btnAceptarAsignacion.disabled = true;

        const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
        const headers = { 'Accept': 'application/json' };
        if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

        fetch(`/admin/asignaciones/${donacionActiva.id}/confirmar?idNecesidadElegida=${necesidadSeleccionada}`, {
          method: 'POST',
          headers,
          redirect: 'manual'
        })
        .then(async res => {
          const data = await res.json().catch(() => ({}));
          if (res.ok) {
            alert('¡Asignación confirmada con éxito!');
            window.location.reload();
          } else {
            const mensajeError = data.mensaje || 'No se pudo confirmar la asignación. Por favor, probá de nuevo.';
            alert(mensajeError);
          }
        })
        .catch(err => {
          console.error('Error de red al confirmar asignación:', err);
          alert('No se pudo confirmar la asignación en este momento. Por favor, probá de nuevo en unos minutos.');
        })
        .finally(() => {
          cerrarConfirmacion();
          btnAceptarAsignacion.textContent = 'Confirmar Asignación';
          btnAceptarAsignacion.disabled = false;
        });
      });*/
      //la logica de mostrar el mensaje de resultado se movio al controller, para poder mostrarlo como html estilizado
      btnAceptarAsignacion.addEventListener('click', () => {
        if (!donacionActiva || !necesidadSeleccionada) return;

        const form = document.createElement('form');
        form.method = 'POST';
        form.action = `/admin/asignaciones/${donacionActiva.id}/confirmar?idNecesidadElegida=${necesidadSeleccionada}`;

        // Inyectar Token CSRF
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
        if (csrfToken) {
          const inputCsrf = document.createElement('input');
          inputCsrf.type = 'hidden';
          inputCsrf.name = '_csrf';
          inputCsrf.value = csrfToken;
          form.appendChild(inputCsrf);
        }

        document.body.appendChild(form);
        form.submit(); // El navegador procesa la redirección nativamente
      });
    }

    // Filtro en vivo para búsqueda manual de entidades
    const filtroEntidades = document.getElementById('filtro-entidades-manual');
    if (filtroEntidades) {
      filtroEntidades.addEventListener('input', (e) => {
        const query = e.target.value.toLowerCase().trim();
        const itemsActuales = document.querySelectorAll('#lista-entidades-manual .entidad-search-item');
        let compatiblesVisibles = 0;
        let totalCompatibles = 0;

        itemsActuales.forEach(item => {
          if (item.id === 'item-sin-entidades-compatibles' || item.id === 'item-sin-coincidencias-filtro' || item.id === 'item-cargando-candidatos') return;

          const esCompatible = item.classList.contains('is-compatible');
          if (!esCompatible) {
            item.style.display = 'none';
            return;
          }

          totalCompatibles++;
          const texto = item.textContent.toLowerCase();
          const coincide = texto.includes(query);
          item.style.display = coincide ? 'flex' : 'none';
          if (coincide) compatiblesVisibles++;
        });

        const itemSinFiltro = document.getElementById('item-sin-coincidencias-filtro');
        if (itemSinFiltro) {
          itemSinFiltro.style.display = (totalCompatibles > 0 && compatiblesVisibles === 0 && query !== '') ? 'flex' : 'none';
        }
      });
    }

    // -------------------------------------------------------------------------
    // PAGINACIÓN, FILTRADO Y PRIORIZACIÓN (TABLA DE DONACIONES EN DEPÓSITO)
    // -------------------------------------------------------------------------
    let paginaActual = 1;
    let elementosPorPagina = 10;
    let filasFiltradasActuales = [];
    let filtroEstadoActivo = 'todos';

    const inputBuscar = document.getElementById('buscar-donacion-deposito');
    const filterTabs = document.querySelectorAll('.filter-tab');
    const selectTamanoPagina = document.getElementById('tamano-pagina');
    const tablaTbody = document.querySelector('.data-table tbody');
    const filaSinResultados = document.getElementById('fila-sin-resultados');
    const filaDepositoVacio = document.getElementById('fila-deposito-vacio');
    const contadorDonacionesTabla = document.getElementById('contador-donaciones-tabla');
    const contenedorPaginas = document.getElementById('contenedor-paginas');
    const btnPagAnterior = document.getElementById('btn-pag-anterior');
    const btnPagSiguiente = document.getElementById('btn-pag-siguiente');

    function actualizarPaginacion() {
      const totalElementos = filasFiltradasActuales.length;
      const totalPaginas = Math.ceil(totalElementos / elementosPorPagina) || 1;

      if (paginaActual > totalPaginas) paginaActual = totalPaginas;
      if (paginaActual < 1) paginaActual = 1;

      const inicioIndex = (paginaActual - 1) * elementosPorPagina;
      const finIndex = inicioIndex + elementosPorPagina;

      filasFiltradasActuales.forEach((fila, index) => {
        fila.style.display = (index >= inicioIndex && index < finIndex) ? '' : 'none';
      });

      if (contadorDonacionesTabla) {
        if (totalElementos === 0) {
          contadorDonacionesTabla.textContent = 'Página 1 de 1 (0 donaciones)';
        } else {
          contadorDonacionesTabla.textContent = `Página ${paginaActual} de ${totalPaginas} (${totalElementos} donaciones)`;
        }
      }

      if (btnPagAnterior) {
        btnPagAnterior.disabled = (paginaActual <= 1 || totalElementos === 0);
        btnPagAnterior.classList.toggle('btn-disabled', btnPagAnterior.disabled);
      }
      if (btnPagSiguiente) {
        btnPagSiguiente.disabled = (paginaActual >= totalPaginas || totalElementos === 0);
        btnPagSiguiente.classList.toggle('btn-disabled', btnPagSiguiente.disabled);
      }

      if (contenedorPaginas) {
        contenedorPaginas.innerHTML = '';
        if (totalPaginas <= 1) return;

        function crearBtn(num) {
          const btn = document.createElement('button');
          btn.type = 'button';
          btn.className = `pagination-page-btn ${num === paginaActual ? 'is-active' : ''}`;
          btn.textContent = num;
          btn.setAttribute('aria-label', `Página ${num}`);
          if (num === paginaActual) {
            btn.setAttribute('aria-current', 'page');
          }
          btn.addEventListener('click', () => {
            paginaActual = num;
            actualizarPaginacion();
          });
          return btn;
        }

        function crearElipsis() {
          const span = document.createElement('span');
          span.className = 'pagination-ellipsis';
          span.textContent = '…';
          span.setAttribute('aria-hidden', 'true');
          return span;
        }

        if (totalPaginas <= 7) {
          for (let i = 1; i <= totalPaginas; i++) {
            contenedorPaginas.appendChild(crearBtn(i));
          }
        } else {
          contenedorPaginas.appendChild(crearBtn(1));
          if (paginaActual > 3) contenedorPaginas.appendChild(crearElipsis());

          const start = Math.max(2, paginaActual - 1);
          const end = Math.min(totalPaginas - 1, paginaActual + 1);
          for (let i = start; i <= end; i++) {
            contenedorPaginas.appendChild(crearBtn(i));
          }

          if (paginaActual < totalPaginas - 2) contenedorPaginas.appendChild(crearElipsis());
          contenedorPaginas.appendChild(crearBtn(totalPaginas));
        }
      }
    }

    function filtrarYOrdenarDonaciones(resetearPagina = true) {
      if (!tablaTbody) return;
      if (resetearPagina) paginaActual = 1;

      const query = (inputBuscar ? inputBuscar.value : '').toLowerCase().trim();
      const todasLasFilas = Array.from(tablaTbody.querySelectorAll('.fila-donacion'));
      filasFiltradasActuales = [];

      todasLasFilas.forEach(fila => {
        const tieneCorrida = fila.dataset.tieneCorrida === 'true';
        const textoFila = fila.textContent.toLowerCase();
        const coincideBusqueda = !query || textoFila.includes(query);

        let coincideEstado = true;
        if (filtroEstadoActivo === 'con-algoritmo') {
          coincideEstado = tieneCorrida;
        } else if (filtroEstadoActivo === 'sin-algoritmo') {
          coincideEstado = !tieneCorrida;
        }

        if (coincideBusqueda && coincideEstado) {
          filasFiltradasActuales.push(fila);
        } else {
          fila.style.display = 'none';
        }
      });

      // Orden: primero con algoritmo, luego sin algoritmo, y dentro por ID descendente
      filasFiltradasActuales.sort((a, b) => {
        const aTiene = a.dataset.tieneCorrida === 'true';
        const bTiene = b.dataset.tieneCorrida === 'true';
        const aId = parseInt(String(a.dataset.id).replace(/\D/g, '')) || 0;
        const bId = parseInt(String(b.dataset.id).replace(/\D/g, '')) || 0;

        if (aTiene !== bTiene) return aTiene ? -1 : 1;
        return bId - aId;
      });

      filasFiltradasActuales.forEach(fila => tablaTbody.appendChild(fila));

      if (filaSinResultados) {
        tablaTbody.appendChild(filaSinResultados);
        filaSinResultados.style.display = (todasLasFilas.length > 0 && filasFiltradasActuales.length === 0) ? '' : 'none';
      }

      if (filaDepositoVacio && todasLasFilas.length === 0) {
        filaDepositoVacio.style.display = '';
      }

      filterTabs.forEach(tab => {
        const esActiva = tab.dataset.filtro === filtroEstadoActivo;
        tab.classList.toggle('is-active', esActiva);
        tab.setAttribute('aria-selected', esActiva ? 'true' : 'false');
      });

      actualizarPaginacion();
    }

    function cambiarFiltro(nuevoFiltro) {
      if (filtroEstadoActivo === nuevoFiltro) return;
      filtroEstadoActivo = nuevoFiltro;
      filtrarYOrdenarDonaciones(true);
    }

    filterTabs.forEach(tab => {
      tab.addEventListener('click', () => {
        cambiarFiltro(tab.dataset.filtro);
      });
    });

    const tablist = document.querySelector('.filter-tabs[role="tablist"]');
    if (tablist) {
      tablist.addEventListener('keydown', (e) => {
        const tabs = Array.from(filterTabs);
        const indexActual = tabs.indexOf(document.activeElement);
        if (indexActual === -1) return;

        let nuevoIndex = -1;
        if (e.key === 'ArrowRight' || e.key === 'ArrowDown') {
          nuevoIndex = (indexActual + 1) % tabs.length;
        } else if (e.key === 'ArrowLeft' || e.key === 'ArrowUp') {
          nuevoIndex = (indexActual - 1 + tabs.length) % tabs.length;
        } else if (e.key === 'Home') {
          nuevoIndex = 0;
        } else if (e.key === 'End') {
          nuevoIndex = tabs.length - 1;
        }

        if (nuevoIndex !== -1) {
          e.preventDefault();
          tabs[nuevoIndex].focus();
          cambiarFiltro(tabs[nuevoIndex].dataset.filtro);
        }
      });
    }

    if (inputBuscar) {
      inputBuscar.addEventListener('input', () => {
        filtrarYOrdenarDonaciones(true);
      });
    }

    if (selectTamanoPagina) {
      selectTamanoPagina.addEventListener('change', () => {
        elementosPorPagina = parseInt(selectTamanoPagina.value) || 10;
        paginaActual = 1;
        actualizarPaginacion();
      });
    }

    if (btnPagAnterior) {
      btnPagAnterior.addEventListener('click', () => {
        if (paginaActual > 1) {
          paginaActual--;
          actualizarPaginacion();
        }
      });
    }

    if (btnPagSiguiente) {
      btnPagSiguiente.addEventListener('click', () => {
        const totalPaginas = Math.ceil(filasFiltradasActuales.length / elementosPorPagina);
        if (paginaActual < totalPaginas) {
          paginaActual++;
          actualizarPaginacion();
        }
      });
    }

    // Inicialización de la tabla
    filtrarYOrdenarDonaciones(true);
  }

  // Inicialización segura según estado del DOM
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', inicializarAsignaciones);
  } else {
    inicializarAsignaciones();
  }

  const formGenerarRankings = document.getElementById('form-generar-rankings');
  const btnGenerarRankings = document.getElementById('btn-generar-rankings');
  const btnGenerarRankingsTexto = document.getElementById('btn-generar-rankings-texto');

  if (formGenerarRankings && btnGenerarRankings) {
    formGenerarRankings.addEventListener('submit', () => {
      btnGenerarRankings.disabled = true;
      if (btnGenerarRankingsTexto) {
        btnGenerarRankingsTexto.textContent = 'Ejecutando algoritmos...';
      }
    });
  }
})();