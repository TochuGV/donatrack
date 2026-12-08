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
    let candidatosDelDia = [];
    const contenedorAlmacen = document.getElementById('almacen-candidatos-algoritmo');
    let errorRankings = contenedorAlmacen?.dataset.errorRankings === 'true';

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

    // Elementos de la columna de Recomendaciones del Algoritmo
    const tabsCriterios = document.getElementById('tabs-criterios-algoritmo');
    const tabSemantica = document.getElementById('tab-criterio-semantica');
    const tabSubatendidas = document.getElementById('tab-criterio-subatendidas');
    const badgeCountSemantica = document.getElementById('badge-count-semantica');
    const badgeCountSubatendidas = document.getElementById('badge-count-subatendidas');
    const criterioResumenBanner = document.getElementById('criterio-algoritmo-resumen');
    const criterioResumenBadge = document.getElementById('criterio-resumen-badge');
    const criterioResumenTexto = document.getElementById('criterio-resumen-texto');
    const notaCriterioUnico = document.getElementById('nota-criterio-unico');
    const anuncioCriterio = document.getElementById('anuncio-criterio-recomendaciones');
    const panelRecomendaciones = document.getElementById('panel-recomendaciones');
    const contenedorSugerencias = document.getElementById('contenedor-sugerencias');
    const navPagRec = document.getElementById('algoritmo-recomendaciones-paginacion');
    const selectTamanoRec = document.getElementById('algoritmo-recomendaciones-tamano-pagina');
    const contadorRec = document.getElementById('algoritmo-recomendaciones-contador');
    const controlesRec = document.getElementById('algoritmo-recomendaciones-controles');
    const paginasRec = document.getElementById('algoritmo-recomendaciones-paginas');
    const btnAnteriorRec = document.getElementById('algoritmo-recomendaciones-btn-anterior');
    const btnSiguienteRec = document.getElementById('algoritmo-recomendaciones-btn-siguiente');
    const tplTarjetaRecomendacion = document.getElementById('tpl-recommendation-card');
    const avisoSinCorrida = document.getElementById('aviso-sin-corrida');
    const btnReintentarRecomendaciones = document.getElementById('btn-reintentar-recomendaciones');
    const tagAlgoritmoEstado = document.getElementById('tag-algoritmo-estado');

    // Elementos del Modal de confirmación
    const modalConfDonacion = document.getElementById('modal-conf-donacion');
    const modalConfEntidad = document.getElementById('modal-conf-entidad');
    const modalConfNecesidad = document.getElementById('modal-conf-necesidad');
    const modalConfMetodo = document.getElementById('modal-conf-metodo');

    let donacionActiva = null;
    let necesidadSeleccionada = null;
    let ultimoTriggerDonacion = null;
    let criterioActivo = null;
    let rankingsPorCriterioActivos = null;
    let listaRecActiva = [];
    let paginaRecActual = 1;
    let recPorPagina = selectTamanoRec ? (parseInt(selectTamanoRec.value, 10) || 5) : 5;
    let mapaNecesidadesActual = new Map();
    let solicitudCandidatosSeq = 0;
    let reintentandoRankings = false;

    // -------------------------------------------------------------------------
    // CONFIGURACIÓN Y RENDERIZADO DINÁMICO DE RECOMENDACIONES DEL ALGORITMO
    // -------------------------------------------------------------------------
    const CRITERIOS_CONFIG = {
      combinacion: {
        clave: 'combinacion',
        etiqueta: 'Combinación',
        badgeClase: 'badge-success',
        explicacion: 'Consenso: coincide con la necesidad activa de la entidad y prioriza entidades con menos entregas recientes.'
      },
      semantica: {
        clave: 'semantica',
        etiqueta: 'Coincidencia semántica',
        badgeClase: 'badge-info',
        explicacion: 'Afinidad directa entre el bien donado y las necesidades activas solicitadas por la entidad.',
        tabEl: tabSemantica
      },
      subatendidas: {
        clave: 'subatendidas',
        etiqueta: 'Entidades sub-atendidas',
        badgeClase: 'badge-warning',
        explicacion: 'Alta prioridad de atención por menor cantidad de donaciones recibidas en el último período.',
        tabEl: tabSubatendidas
      }
    };

    function normalizarTexto(texto) {
      return String(texto || '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim();
    }

    function clasificarOrigen(algoritmoOrigen) {
      const norm = normalizarTexto(algoritmoOrigen);
      if (norm.includes('combin')) return 'combinacion';
      if (norm.includes('semant')) return 'semantica';
      if (norm.includes('priorid') || norm.includes('subatend') || norm.includes('sub-atend')) {
        return 'subatendidas';
      }
      return 'combinacion';
    }

    function formatearCantidadOpciones(cantidad) {
      if (!cantidad || cantidad <= 0) return 'Sin opciones disponibles';
      if (cantidad === 1) return '1 opción disponible';
      return `${cantidad} opciones disponibles`;
    }

    function anunciarEstadoRecomendaciones(mensaje) {
      if (!anuncioCriterio || !mensaje) return;
      anuncioCriterio.textContent = '';
      requestAnimationFrame(() => {
        anuncioCriterio.textContent = mensaje;
      });
    }

    function extraerRankingsPorCriterio(resultadoDonacion, mapaNecesidades) {
      const agrupado = {
        combinacion: [],
        semantica: [],
        subatendidas: []
      };

      if (!resultadoDonacion || !Array.isArray(resultadoDonacion.ranking)) {
        return agrupado;
      }

      const vistosPorCriterio = {
        combinacion: new Set(),
        semantica: new Set(),
        subatendidas: new Set()
      };

      resultadoDonacion.ranking.forEach(r => {
        const clave = clasificarOrigen(r.algoritmoOrigen || r.origen);
        const listaCandidatos = Array.isArray(r.candidatos) ? r.candidatos : [];
        const vistos = vistosPorCriterio[clave];

        listaCandidatos.forEach((cand, idxOriginal) => {
          const idNec = String(cand.idNecesidad || cand.id || '');
          if (!idNec || vistos.has(idNec)) return;
          vistos.add(idNec);

          const detalleNec = mapaNecesidades.get(idNec);
          const puntajeNum = cand.puntaje !== null && cand.puntaje !== undefined && !Number.isNaN(Number(cand.puntaje))
            ? Number(cand.puntaje)
            : null;

          agrupado[clave].push({
            idNecesidad: idNec,
            nombreEntidad: cand.nombreEntidadBeneficiaria || cand.nombreEntidad || cand.razonSocial || 'Entidad Beneficiaria',
            algoritmoOrigen: r.algoritmoOrigen || r.origen || CRITERIOS_CONFIG[clave].etiqueta,
            puntaje: puntajeNum,
            ordenOriginal: idxOriginal,
            descripcion: detalleNec?.descripcion || ''
          });
        });
      });

      Object.keys(agrupado).forEach(clave => {
        agrupado[clave].sort((a, b) => {
          if (a.puntaje !== null && b.puntaje !== null && b.puntaje !== a.puntaje) {
            return b.puntaje - a.puntaje;
          }
          return a.ordenOriginal - b.ordenOriginal;
        });
      });

      return agrupado;
    }

    function mostrarAvisoRecomendaciones({ tipo, titulo, mensaje, hint, textoTag, badgeHeroClase, badgeHeroTexto, textoAnuncio }) {
      if (tabsCriterios) tabsCriterios.hidden = true;
      if (criterioResumenBanner) criterioResumenBanner.hidden = true;
      if (notaCriterioUnico) notaCriterioUnico.hidden = true;
      if (panelRecomendaciones) panelRecomendaciones.hidden = true;
      if (navPagRec) navPagRec.hidden = true;
      if (contenedorSugerencias) contenedorSugerencias.innerHTML = '';
      listaRecActiva = [];
      paginaRecActual = 1;

      if (avisoSinCorrida) {
        avisoSinCorrida.hidden = false;
        avisoSinCorrida.classList.remove('state-notice--warning', 'state-notice--danger', 'state-notice--info');
        avisoSinCorrida.classList.add(tipo === 'danger' ? 'state-notice--danger' : 'state-notice--warning');
        avisoSinCorrida.setAttribute('role', tipo === 'danger' ? 'alert' : 'status');

        const elTitulo = avisoSinCorrida.querySelector('.state-notice__title');
        const elMensaje = avisoSinCorrida.querySelector('.state-notice__message');
        const elHint = avisoSinCorrida.querySelector('.state-notice__hint');
        if (elTitulo) elTitulo.textContent = titulo;
        if (elMensaje) elMensaje.textContent = mensaje;
        if (elHint) elHint.textContent = hint;
      }

      if (tagAlgoritmoEstado) tagAlgoritmoEstado.textContent = textoTag;
      if (heroBadgeCorrida) {
        heroBadgeCorrida.className = badgeHeroClase;
        heroBadgeCorrida.textContent = badgeHeroTexto;
      }

      if (textoAnuncio) {
        anunciarEstadoRecomendaciones(textoAnuncio);
      }
    }

    function actualizarResumenCriterio(claveCriterio) {
      if (!criterioResumenBanner) return;
      const meta = CRITERIOS_CONFIG[claveCriterio] || CRITERIOS_CONFIG.combinacion;
      criterioResumenBanner.hidden = false;
      if (criterioResumenBadge) {
        criterioResumenBadge.className = `badge criteria-summary-banner__badge ${meta.badgeClase}`;
        criterioResumenBadge.textContent = meta.etiqueta;
      }
      if (criterioResumenTexto) {
        criterioResumenTexto.textContent = meta.explicacion;
      }
    }

    function renderizarPaginaRecomendaciones({ reiniciarScroll = true } = {}) {
      if (!contenedorSugerencias || !criterioActivo) return;
      const meta = CRITERIOS_CONFIG[criterioActivo] || CRITERIOS_CONFIG.combinacion;
      const total = listaRecActiva.length;
      const totalPaginas = Math.ceil(total / recPorPagina) || 1;

      if (paginaRecActual > totalPaginas) paginaRecActual = totalPaginas;
      if (paginaRecActual < 1) paginaRecActual = 1;

      const inicio = (paginaRecActual - 1) * recPorPagina;
      const visibles = listaRecActiva.slice(inicio, inicio + recPorPagina);

      contenedorSugerencias.innerHTML = '';
      const fragmento = document.createDocumentFragment();

      visibles.forEach((cand, idxLocal) => {
        const indiceGlobal = inicio + idxLocal;
        const esTop = indiceGlobal === 0;
        let li;
        let card;

        if (tplTarjetaRecomendacion && tplTarjetaRecomendacion.content) {
          const clon = tplTarjetaRecomendacion.content.cloneNode(true);
          li = clon.querySelector('li');
          card = clon.querySelector('article');
        } else {
          li = document.createElement('li');
          li.className = 'suggestion-list__item';
          card = document.createElement('article');
          card.className = 'recommendation-card';
          li.appendChild(card);
        }

        if (esTop) {
          card.classList.add('recommendation-card--top');
        }

        const elNombre = card.querySelector('.recommendation-entity-name');
        if (elNombre) elNombre.textContent = cand.nombreEntidad;

        const elSubtitulo = card.querySelector('.recommendation-need-subtitle');
        if (elSubtitulo) {
          elSubtitulo.textContent = cand.descripcion
            ? `Nec. #${cand.idNecesidad} · ${cand.descripcion}`
            : `Nec. #${cand.idNecesidad}`;
        }

        const elRankBadge = card.querySelector('.recommendation-rank-badge');
        if (elRankBadge) {
          elRankBadge.className = esTop ? 'recommendation-badge-top' : 'recommendation-badge-alt';
          elRankBadge.textContent = esTop ? '#1 Opción Recomendada' : `Alternativa #${indiceGlobal + 1}`;
        }

        const elCriterioBadge = card.querySelector('.recommendation-criteria-badge');
        if (elCriterioBadge) {
          elCriterioBadge.className = `badge recommendation-criteria-badge ${meta.badgeClase}`;
          elCriterioBadge.textContent = meta.etiqueta;
        }

        const btnAsignar = card.querySelector('.btn-asignar-sugerencia');
        if (btnAsignar) {
          btnAsignar.className = `btn ${esTop ? 'btn-primary' : 'btn-outline'} btn-asignar-sugerencia`;
          btnAsignar.textContent = esTop ? `Asignar a ${cand.nombreEntidad}` : 'Elegir esta opción';
          btnAsignar.setAttribute(
            'aria-label',
            esTop
              ? `Asignar donación a ${cand.nombreEntidad}, opción recomendada número 1`
              : `Elegir a ${cand.nombreEntidad}, alternativa número ${indiceGlobal + 1}`
          );
          btnAsignar.dataset.entidad = cand.nombreEntidad;
          btnAsignar.dataset.idNecesidad = cand.idNecesidad;
          btnAsignar.dataset.metodo = esTop
            ? `${meta.etiqueta} · Recomendación Principal #1`
            : `${meta.etiqueta} · Alternativa #${indiceGlobal + 1}`;
        }

        fragmento.appendChild(li);
      });

      contenedorSugerencias.appendChild(fragmento);

      if (panelRecomendaciones) {
        if (reiniciarScroll) panelRecomendaciones.scrollTop = 0;
        const esScrolleable = panelRecomendaciones.scrollHeight > panelRecomendaciones.clientHeight;
        if (esScrolleable) {
          panelRecomendaciones.setAttribute('tabindex', '0');
        } else {
          panelRecomendaciones.removeAttribute('tabindex');
        }
      }

      if (tagAlgoritmoEstado) {
        tagAlgoritmoEstado.textContent = formatearCantidadOpciones(total);
      }

      if (navPagRec) {
        navPagRec.hidden = total === 0;
      }

      if (contadorRec) {
        const etiqueta = total === 1 ? '1 opción' : `${total} opciones`;
        contadorRec.textContent = `Página ${paginaRecActual} de ${totalPaginas} (${etiqueta})`;
      }

      if (controlesRec) {
        controlesRec.hidden = totalPaginas <= 1;
      }

      if (btnAnteriorRec) {
        btnAnteriorRec.disabled = (paginaRecActual <= 1 || total === 0);
        btnAnteriorRec.classList.toggle('btn-disabled', btnAnteriorRec.disabled);
      }

      if (btnSiguienteRec) {
        btnSiguienteRec.disabled = (paginaRecActual >= totalPaginas || total === 0);
        btnSiguienteRec.classList.toggle('btn-disabled', btnSiguienteRec.disabled);
      }

      UICore.renderizarPaginasPaginacion(
        paginasRec,
        paginaRecActual,
        totalPaginas,
        (num) => {
          paginaRecActual = num;
          renderizarPaginaRecomendaciones({ reiniciarScroll: true });
        },
        5
      );
    }

    function renderizarTarjetasCriterio(claveCriterio, listaCandidatos, { resetearPagina = true } = {}) {
      if (!contenedorSugerencias) return;
      criterioActivo = claveCriterio;
      listaRecActiva = Array.isArray(listaCandidatos) ? listaCandidatos : [];
      if (resetearPagina) {
        paginaRecActual = 1;
      }
      actualizarResumenCriterio(claveCriterio);
      renderizarPaginaRecomendaciones({ reiniciarScroll: resetearPagina });
    }

    if (selectTamanoRec) {
      selectTamanoRec.addEventListener('change', () => {
        recPorPagina = parseInt(selectTamanoRec.value, 10) || 5;
        paginaRecActual = 1;
        renderizarPaginaRecomendaciones({ reiniciarScroll: true });
      });
    }

    if (btnAnteriorRec) {
      btnAnteriorRec.addEventListener('click', () => {
        if (paginaRecActual > 1) {
          paginaRecActual--;
          renderizarPaginaRecomendaciones({ reiniciarScroll: true });
        }
      });
    }

    if (btnSiguienteRec) {
      btnSiguienteRec.addEventListener('click', () => {
        const totalPaginas = Math.ceil(listaRecActiva.length / recPorPagina) || 1;
        if (paginaRecActual < totalPaginas) {
          paginaRecActual++;
          renderizarPaginaRecomendaciones({ reiniciarScroll: true });
        }
      });
    }

    function aplicarCriterioEnPanel(claveCriterio, { anunciar = false, resetearPagina = true } = {}) {
      if (!rankingsPorCriterioActivos) return;
      const lista = rankingsPorCriterioActivos[claveCriterio] || [];
      const meta = CRITERIOS_CONFIG[claveCriterio] || CRITERIOS_CONFIG.combinacion;

      criterioActivo = claveCriterio;

      if (panelRecomendaciones && meta.tabEl && tabsCriterios && !tabsCriterios.hidden) {
        panelRecomendaciones.setAttribute('role', 'tabpanel');
        panelRecomendaciones.setAttribute('aria-labelledby', meta.tabEl.id);
        panelRecomendaciones.removeAttribute('aria-label');
      }

      renderizarTarjetasCriterio(claveCriterio, lista, { resetearPagina });

      if (anunciar) {
        anunciarEstadoRecomendaciones(
          `Criterio activo: ${meta.etiqueta}. ${formatearCantidadOpciones(lista.length)}.`
        );
      }
    }

    const controladorTabsCriterios = UICore.vincularTablistAccesible(tabsCriterios, {
      selectorTabs: '.criteria-tab[role="tab"]',
      onChange: (tabEl) => {
        const nuevaClave = tabEl?.dataset.criterio;
        if (!nuevaClave || !rankingsPorCriterioActivos) return;
        aplicarCriterioEnPanel(nuevaClave, { anunciar: true });
      }
    });

    function renderizarRecomendaciones(idDonacion, { preservarCriterio = false, anunciar = false } = {}) {
      if (!contenedorSugerencias) return;

      if (errorRankings) {
        criterioActivo = null;
        rankingsPorCriterioActivos = null;
        mostrarAvisoRecomendaciones({
          tipo: 'danger',
          titulo: 'No se pudieron cargar las recomendaciones',
          mensaje: 'Ocurrió un inconveniente al consultar el servicio de donaciones para obtener el ranking del algoritmo.',
          hint: 'Podés reintentar la carga o elegir una entidad en Asignación Manual Directa.',
          textoTag: 'Error al cargar',
          badgeHeroClase: 'badge badge-danger',
          badgeHeroTexto: 'Error al cargar recomendaciones',
          textoAnuncio: anunciar
            ? 'No se pudieron cargar las recomendaciones del algoritmo. Podés reintentar o usar Asignación Manual Directa.'
            : null
        });
        return;
      }

      const idBuscado = String(idDonacion);
      const resultadoDonacion = candidatosDelDia.find(c =>
        String(c.idDonacion) === idBuscado ||
        String(c.id) === idBuscado ||
        String(c.idCandidatoAsignacion) === idBuscado
      );

      const porCriterio = extraerRankingsPorCriterio(resultadoDonacion, mapaNecesidadesActual);
      rankingsPorCriterioActivos = porCriterio;

      const tieneCombinacion = porCriterio.combinacion.length > 0;
      const tieneSemantica = porCriterio.semantica.length > 0;
      const tieneSubatendidas = porCriterio.subatendidas.length > 0;

      // Caso 1: Hay lista combinada -> sin tablist, no se muestran criterios separados
      if (tieneCombinacion) {
        if (tabsCriterios) tabsCriterios.hidden = true;
        if (notaCriterioUnico) notaCriterioUnico.hidden = true;
        if (avisoSinCorrida) avisoSinCorrida.hidden = true;
        if (panelRecomendaciones) {
          panelRecomendaciones.hidden = false;
          panelRecomendaciones.setAttribute('role', 'region');
          panelRecomendaciones.setAttribute('aria-label', 'Recomendaciones combinadas del algoritmo');
          panelRecomendaciones.removeAttribute('aria-labelledby');
        }
        if (heroBadgeCorrida) {
          heroBadgeCorrida.className = 'badge badge-success';
          heroBadgeCorrida.textContent = 'Recomendaciones combinadas';
        }
        criterioActivo = 'combinacion';
        renderizarTarjetasCriterio('combinacion', porCriterio.combinacion, { resetearPagina: !preservarCriterio });
        if (anunciar) {
          anunciarEstadoRecomendaciones(
            `Recomendaciones combinadas cargadas. ${formatearCantidadOpciones(porCriterio.combinacion.length)}.`
          );
        }
        return;
      }

      // Caso 2: Combinación vacía y ambos criterios separados con resultados -> mostrar tablist
      if (tieneSemantica && tieneSubatendidas) {
        if (avisoSinCorrida) avisoSinCorrida.hidden = true;
        if (notaCriterioUnico) notaCriterioUnico.hidden = true;
        if (tabsCriterios) tabsCriterios.hidden = false;
        if (panelRecomendaciones) panelRecomendaciones.hidden = false;

        if (badgeCountSemantica) badgeCountSemantica.textContent = String(porCriterio.semantica.length);
        if (badgeCountSubatendidas) badgeCountSubatendidas.textContent = String(porCriterio.subatendidas.length);

        const claveInicial = (preservarCriterio && (criterioActivo === 'semantica' || criterioActivo === 'subatendidas'))
          ? criterioActivo
          : 'semantica';
        const tabObjetivo = CRITERIOS_CONFIG[claveInicial].tabEl;

        if (controladorTabsCriterios && tabObjetivo) {
          controladorTabsCriterios.activar(tabObjetivo, { enfocar: false, anunciarCambio: false, emitir: false });
        }

        if (heroBadgeCorrida) {
          heroBadgeCorrida.className = 'badge badge-success';
          heroBadgeCorrida.textContent = 'Criterios separados';
        }

        aplicarCriterioEnPanel(claveInicial, { anunciar, resetearPagina: !preservarCriterio });
        return;
      }

      // Caso 3 (Opción A): Combinación vacía y solo 1 criterio separado con resultados -> sin tablist vacío
      if (tieneSemantica || tieneSubatendidas) {
        const claveUnica = tieneSemantica ? 'semantica' : 'subatendidas';
        const claveVacia = tieneSemantica ? 'subatendidas' : 'semantica';
        const metaUnica = CRITERIOS_CONFIG[claveUnica];
        const metaVacia = CRITERIOS_CONFIG[claveVacia];

        if (tabsCriterios) tabsCriterios.hidden = true;
        if (avisoSinCorrida) avisoSinCorrida.hidden = true;
        if (notaCriterioUnico) {
          notaCriterioUnico.hidden = false;
          notaCriterioUnico.textContent = `Mostrando resultados por ${metaUnica.etiqueta}. El criterio de ${metaVacia.etiqueta} no arrojó opciones para esta donación.`;
        }
        if (panelRecomendaciones) {
          panelRecomendaciones.hidden = false;
          panelRecomendaciones.setAttribute('role', 'region');
          panelRecomendaciones.setAttribute('aria-label', `Recomendaciones por ${metaUnica.etiqueta}`);
          panelRecomendaciones.removeAttribute('aria-labelledby');
        }
        if (heroBadgeCorrida) {
          heroBadgeCorrida.className = 'badge badge-success';
          heroBadgeCorrida.textContent = metaUnica.etiqueta;
        }

        criterioActivo = claveUnica;
        renderizarTarjetasCriterio(claveUnica, porCriterio[claveUnica], { resetearPagina: !preservarCriterio });
        if (anunciar) {
          anunciarEstadoRecomendaciones(
            `Mostrando recomendaciones por ${metaUnica.etiqueta}. ${formatearCantidadOpciones(porCriterio[claveUnica].length)}.`
          );
        }
        return;
      }

      // Caso 4: Todas las listas vinieron vacías -> sin tablist, aviso claro + Reintentar
      criterioActivo = null;
      mostrarAvisoRecomendaciones({
        tipo: 'warning',
        titulo: 'Sin recomendaciones automáticas para esta donación',
        mensaje: 'El algoritmo no encontró entidades con necesidades compatibles en la corrida de hoy.',
        hint: 'Podés reintentar la carga o elegir una entidad en Asignación Manual Directa.',
        textoTag: formatearCantidadOpciones(0),
        badgeHeroClase: 'badge badge-info',
        badgeHeroTexto: 'Asignación manual',
        textoAnuncio: anunciar
          ? 'No hay recomendaciones automáticas disponibles para esta donación. Podés reintentar o usar Asignación Manual Directa.'
          : null
      });
    }

    function actualizarEstadoTablaTrasRecargaRankings() {
      const idsConCandidatos = new Set();
      candidatosDelDia.forEach(item => {
        const porCriterio = extraerRankingsPorCriterio(item, new Map());
        const tieneOpciones = porCriterio.combinacion.length > 0
          || porCriterio.semantica.length > 0
          || porCriterio.subatendidas.length > 0;
        if (tieneOpciones && item.idDonacion !== undefined && item.idDonacion !== null) {
          idsConCandidatos.add(String(item.idDonacion));
        }
      });

      const filas = document.querySelectorAll('.fila-donacion');
      let conRec = 0;
      let sinRec = 0;

      filas.forEach(fila => {
        const tiene = idsConCandidatos.has(String(fila.dataset.id));
        fila.dataset.tieneCorrida = tiene ? 'true' : 'false';
        const btnFila = fila.querySelector('.btn-accion-asignar');
        if (btnFila) btnFila.dataset.tieneCorrida = tiene ? 'true' : 'false';
        const badgeFila = fila.querySelector('.badge');
        if (badgeFila) {
          badgeFila.className = tiene ? 'badge badge-success' : 'badge badge-info';
          badgeFila.textContent = tiene ? 'Recomendaciones Listas' : 'Asignación Manual';
        }
        if (tiene) conRec++; else sinRec++;
      });

      const badgeConRec = document.getElementById('badge-count-con-rec');
      const badgeSinRec = document.getElementById('badge-count-sin-rec');
      if (badgeConRec) badgeConRec.textContent = String(conRec);
      if (badgeSinRec) badgeSinRec.textContent = String(sinRec);
    }

    async function reintentarCargaRecomendaciones() {
      if (!donacionActiva || reintentandoRankings) return;
      reintentandoRankings = true;

      const btn = btnReintentarRecomendaciones;
      const textoSpan = btn?.querySelector('.btn-text');
      const textoOriginal = textoSpan ? textoSpan.textContent : 'Reintentar';

      if (btn) {
        btn.disabled = true;
        btn.classList.add('btn-loading');
        btn.setAttribute('aria-busy', 'true');
        if (textoSpan) textoSpan.textContent = 'Reintentando...';
      }

      anunciarEstadoRecomendaciones('Reintentando cargar las recomendaciones del algoritmo...');

      try {
        const respuesta = await fetch('/admin/asignaciones/rankings', {
          headers: { 'Accept': 'application/json' }
        });
        if (!respuesta.ok) {
          console.error(`Error al reintentar carga de recomendaciones: HTTP ${respuesta.status}`);
          errorRankings = true;
          renderizarRecomendaciones(donacionActiva.id, { preservarCriterio: false, anunciar: true });
          return;
        }

        const datos = await respuesta.json();
        candidatosDelDia = Array.isArray(datos) ? datos : [];
        errorRankings = false;
        actualizarEstadoTablaTrasRecargaRankings();
        renderizarRecomendaciones(donacionActiva.id, { preservarCriterio: false, anunciar: true });
      } catch (err) {
        console.error('Error al reintentar carga de recomendaciones:', err);
        errorRankings = true;
        renderizarRecomendaciones(donacionActiva.id, { preservarCriterio: false, anunciar: true });
      } finally {
        reintentandoRankings = false;
        if (btn) {
          btn.disabled = false;
          btn.classList.remove('btn-loading');
          btn.removeAttribute('aria-busy');
          if (textoSpan) textoSpan.textContent = textoOriginal;
          if (avisoSinCorrida && !avisoSinCorrida.hidden) {
            btn.focus();
          }
        }
      }
    }

    if (btnReintentarRecomendaciones) {
      btnReintentarRecomendaciones.addEventListener('click', reintentarCargaRecomendaciones);
    }
    // -------------------------------------------------------------------------
    // CANDIDATOS MANUALES COMPATIBLES (LLAMADA A LA API)
    // -------------------------------------------------------------------------
    function cargarCandidatosManuales(idDonacion, subcategoriaDonacion) {
      const contenedor = document.getElementById('lista-entidades-manual');
      if (!contenedor) return;

      const solicitudActual = ++solicitudCandidatosSeq;
      const itemCargando = document.getElementById('item-cargando-candidatos');
      const itemSinCompatibles = document.getElementById('item-sin-entidades-compatibles');
      const itemSinFiltro = document.getElementById('item-sin-coincidencias-filtro');
      const textoSubcatVacia = document.getElementById('texto-subcat-vacia');
      const inputFiltro = document.getElementById('filtro-entidades-manual');

      if (inputFiltro) inputFiltro.value = '';
      if (itemSinFiltro) itemSinFiltro.style.display = 'none';
      if (itemSinCompatibles) itemSinCompatibles.style.display = 'none';
      resetearPaginacionManual();

      // Limpiar tarjetas previas
      contenedor.querySelectorAll('.entidad-search-item:not(#item-cargando-candidatos):not(#item-sin-entidades-compatibles):not(#item-sin-coincidencias-filtro)').forEach(el => el.remove());

      if (itemCargando) itemCargando.style.display = 'flex';

      fetch(`/admin/asignaciones/donaciones/${idDonacion}/candidatos`)
          .then(res => {
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            return res.json();
          })
          .then(candidatos => {
            if (solicitudActual !== solicitudCandidatosSeq) return;
            if (itemCargando) itemCargando.style.display = 'none';

            const mapaNecesidades = new Map();
            (candidatos || []).forEach(entidad => {
              (entidad.necesidades || []).forEach(nec => {
                mapaNecesidades.set(String(nec.id), nec);
              });
            });
            mapaNecesidadesActual = mapaNecesidades;
            renderizarRecomendaciones(idDonacion, { preservarCriterio: true, anunciar: false });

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

            filtrarYPaginarEntidadesManuales(true);
          })
          .catch(err => {
            if (solicitudActual !== solicitudCandidatosSeq) return;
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
      criterioActivo = null;
      rankingsPorCriterioActivos = null;
      mapaNecesidadesActual = new Map();

      if (heroTagId) heroTagId.textContent = `#DS-${datos.id}`;
      if (heroTagCategoria) heroTagCategoria.textContent = datos.categoria || 'Donación';
      if (heroDonacionTitulo) heroDonacionTitulo.textContent = `Asignando Donación #DS-${datos.id}`;
      if (heroDonacionSubtitulo) heroDonacionSubtitulo.textContent = `Registrada el ${datos.fecha || 'Reciente'}`;
      if (heroValCantidad) heroValCantidad.textContent = datos.cantidad || '-';

      renderizarRecomendaciones(datos.id, { preservarCriterio: false, anunciar: true });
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
      if (modalConfEntidad) modalConfEntidad.textContent = entidad || '-';
      if (modalConfNecesidad) modalConfNecesidad.textContent = `#${idNecesidad}`;
      if (modalConfMetodo) modalConfMetodo.textContent = metodo || 'Asignación';

      if (UICore.abrirModal) {
        UICore.abrirModal(modalConfirmacion, triggerEl);
      } else if (modalConfirmacion) {
        modalConfirmacion.classList.add('is-active');
        modalConfirmacion.classList.remove('is-closed');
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
        abrirConfirmacion(entidad, idNec, 'Asignación Manual Directa', btnManual);
      }
    });

    // Confirmar Asignación definitiva llamando al endpoint POST del BFF
    if (btnAceptarAsignacion) {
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
        form.submit();
      });
    }

    // -------------------------------------------------------------------------
    // FILTRO EN VIVO Y PAGINACIÓN DE ENTIDADES MANUALES (SELECCIÓN LIBRE)
    // -------------------------------------------------------------------------
    let paginaManualActual = 1;
    let manualPorPagina = 5;
    let itemsManualesFiltrados = [];
    let totalCompatiblesManuales = 0;

    const filtroEntidades = document.getElementById('filtro-entidades-manual');
    const navPagManual = document.getElementById('manual-entidades-paginacion');
    const selectTamanoManual = document.getElementById('manual-entidades-tamano-pagina');
    const contadorManual = document.getElementById('manual-entidades-contador');
    const controlesManual = document.getElementById('manual-entidades-controles');
    const paginasManual = document.getElementById('manual-entidades-paginas');
    const btnAnteriorManual = document.getElementById('manual-entidades-btn-anterior');
    const btnSiguienteManual = document.getElementById('manual-entidades-btn-siguiente');

    if (selectTamanoManual) {
      manualPorPagina = parseInt(selectTamanoManual.value, 10) || 5;
    }

    function resetearPaginacionManual() {
      paginaManualActual = 1;
      itemsManualesFiltrados = [];
      totalCompatiblesManuales = 0;
      if (navPagManual) navPagManual.hidden = true;
      if (paginasManual) paginasManual.innerHTML = '';
    }

    function actualizarPaginacionManual() {
      const totalFiltrados = itemsManualesFiltrados.length;
      const totalPaginas = Math.ceil(totalFiltrados / manualPorPagina) || 1;

      if (paginaManualActual > totalPaginas) paginaManualActual = totalPaginas;
      if (paginaManualActual < 1) paginaManualActual = 1;

      const inicio = (paginaManualActual - 1) * manualPorPagina;
      const fin = inicio + manualPorPagina;

      document.querySelectorAll('#lista-entidades-manual .entidad-search-item.is-compatible').forEach(item => {
        item.style.display = 'none';
      });

      itemsManualesFiltrados.forEach((item, index) => {
        item.style.display = (index >= inicio && index < fin) ? 'flex' : 'none';
      });

      if (navPagManual) {
        navPagManual.hidden = (totalCompatiblesManuales === 0 || totalFiltrados === 0);
      }

      if (contadorManual) {
        const etiqueta = totalFiltrados === 1 ? '1 entidad' : `${totalFiltrados} entidades`;
        contadorManual.textContent = `Página ${paginaManualActual} de ${totalPaginas} (${etiqueta})`;
      }

      if (controlesManual) {
        controlesManual.hidden = totalPaginas <= 1;
      }

      if (btnAnteriorManual) {
        btnAnteriorManual.disabled = (paginaManualActual <= 1 || totalFiltrados === 0);
        btnAnteriorManual.classList.toggle('btn-disabled', btnAnteriorManual.disabled);
      }

      if (btnSiguienteManual) {
        btnSiguienteManual.disabled = (paginaManualActual >= totalPaginas || totalFiltrados === 0);
        btnSiguienteManual.classList.toggle('btn-disabled', btnSiguienteManual.disabled);
      }

      UICore.renderizarPaginasPaginacion(
        paginasManual,
        paginaManualActual,
        totalPaginas,
        (num) => {
          paginaManualActual = num;
          actualizarPaginacionManual();
        },
        5
      );
    }

    function filtrarYPaginarEntidadesManuales(resetearPagina = true) {
      if (resetearPagina) paginaManualActual = 1;
      const query = (filtroEntidades ? filtroEntidades.value : '').toLowerCase().trim();
      const itemsActuales = document.querySelectorAll('#lista-entidades-manual .entidad-search-item');

      itemsManualesFiltrados = [];
      totalCompatiblesManuales = 0;

      itemsActuales.forEach(item => {
        if (item.id === 'item-sin-entidades-compatibles' || item.id === 'item-sin-coincidencias-filtro' || item.id === 'item-cargando-candidatos') return;

        if (!item.classList.contains('is-compatible')) {
          item.style.display = 'none';
          return;
        }

        totalCompatiblesManuales++;
        const texto = item.textContent.toLowerCase();
        if (!query || texto.includes(query)) {
          itemsManualesFiltrados.push(item);
        } else {
          item.style.display = 'none';
        }
      });

      const itemSinFiltro = document.getElementById('item-sin-coincidencias-filtro');
      if (itemSinFiltro) {
        itemSinFiltro.style.display = (totalCompatiblesManuales > 0 && itemsManualesFiltrados.length === 0 && query !== '') ? 'flex' : 'none';
      }

      actualizarPaginacionManual();
    }

    if (filtroEntidades) {
      filtroEntidades.addEventListener('input', () => {
        filtrarYPaginarEntidadesManuales(true);
      });
    }

    if (selectTamanoManual) {
      selectTamanoManual.addEventListener('change', () => {
        manualPorPagina = parseInt(selectTamanoManual.value, 10) || 5;
        paginaManualActual = 1;
        actualizarPaginacionManual();
      });
    }

    if (btnAnteriorManual) {
      btnAnteriorManual.addEventListener('click', () => {
        if (paginaManualActual > 1) {
          paginaManualActual--;
          actualizarPaginacionManual();
        }
      });
    }

    if (btnSiguienteManual) {
      btnSiguienteManual.addEventListener('click', () => {
        const totalPaginas = Math.ceil(itemsManualesFiltrados.length / manualPorPagina) || 1;
        if (paginaManualActual < totalPaginas) {
          paginaManualActual++;
          actualizarPaginacionManual();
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
    const tablistFiltro = document.querySelector('#vista-listado .filter-tabs[role="tablist"]');
    const filterTabs = tablistFiltro ? tablistFiltro.querySelectorAll('.filter-tab[role="tab"]') : [];
    const anuncioFiltroDonaciones = document.getElementById('anuncio-filtro-donaciones');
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

      UICore.renderizarPaginasPaginacion(
        contenedorPaginas,
        paginaActual,
        totalPaginas,
        (num) => {
          paginaActual = num;
          actualizarPaginacion();
        },
        7
      );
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
        filaSinResultados.hidden = !(todasLasFilas.length > 0 && filasFiltradasActuales.length === 0);
      }

      if (filaDepositoVacio && todasLasFilas.length === 0) {
        filaDepositoVacio.hidden = false;
      }

      filterTabs.forEach(tab => {
        const esActiva = tab.dataset.filtro === filtroEstadoActivo;
        tab.classList.toggle('is-active', esActiva);
        tab.setAttribute('aria-selected', esActiva ? 'true' : 'false');
        tab.setAttribute('tabindex', esActiva ? '0' : '-1');
      });

      actualizarPaginacion();
    }

    function cambiarFiltro(nuevoFiltro) {
      if (filtroEstadoActivo === nuevoFiltro) return;
      filtroEstadoActivo = nuevoFiltro;
      filtrarYOrdenarDonaciones(true);
    }

    UICore.vincularTablistAccesible(tablistFiltro, {
      selectorTabs: '.filter-tab[role="tab"]',
      liveRegion: anuncioFiltroDonaciones,
      onChange: (tabEl) => {
        cambiarFiltro(tabEl.dataset.filtro);
      },
      obtenerAnuncio: (tabEl) => {
        const etiqueta = tabEl.querySelector('span')?.textContent?.trim() || 'Filtro';
        const cantidad = filasFiltradasActuales.length;
        const resumen = cantidad === 1 ? '1 donación encontrada' : `${cantidad} donaciones encontradas`;
        return `Filtro activo: ${etiqueta}. ${resumen}.`;
      }
    });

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
})();