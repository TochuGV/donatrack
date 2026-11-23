(() => {
  'use strict';

  const contenedor = document.querySelector('[data-mapa-entidades]');
  if (!contenedor) return;

  const apiUrlEntidades = contenedor.dataset.apiEntidades || '/mapa-entidades/entidades';
  const apiEntregasBase = contenedor.dataset.apiEntregasBase || '/mapa-entidades';
  const canvasEl = contenedor.querySelector('[data-mapa-canvas]');
  const skeletonMapaEl = contenedor.querySelector('[data-mapa-skeleton]');
  const toastErrorEl = contenedor.querySelector('[data-mapa-error]');
  const toastErrorTextoEl = contenedor.querySelector('[data-mapa-error-texto]');
  const btnReintentarMapaEl = contenedor.querySelector('[data-mapa-reintentar]');
  const anuncioEl = document.querySelector('[data-mapa-anuncio]');

  const backdropEl = contenedor.querySelector('[data-detalle-backdrop]');
  const panelEl = contenedor.querySelector('[data-detalle-panel]');
  const tituloEl = contenedor.querySelector('[data-detalle-nombre]');
  const localidadEl = contenedor.querySelector('[data-detalle-localidad]');
  const btnCerrarEl = contenedor.querySelector('[data-detalle-cerrar]');

  const skeletonDetalleEl = contenedor.querySelector('[data-detalle-skeleton]');
  const errorDetalleEl = contenedor.querySelector('[data-detalle-error]');
  const btnReintentarDetalleEl = contenedor.querySelector('[data-detalle-reintentar]');
  const contenidoDetalleEl = contenedor.querySelector('[data-detalle-contenido]');
  const listaEntregasEl = contenedor.querySelector('[data-detalle-lista]');
  const hayMasEl = contenedor.querySelector('[data-detalle-hay-mas]');
  const vacioDetalleEl = contenedor.querySelector('[data-detalle-vacio]');
  const fechaAltaEl = contenedor.querySelector('[data-detalle-fecha-alta]');
  const lightboxEl = document.querySelector('[data-entrega-lightbox]');
  const lightboxImgEl = lightboxEl?.querySelector('[data-lightbox-img]');
  const lightboxTituloEl = lightboxEl?.querySelector('[data-lightbox-titulo]');
  const lightboxMetaEl = lightboxEl?.querySelector('[data-lightbox-meta]');
  const lightboxCerrarBtns = lightboxEl ? lightboxEl.querySelectorAll('[data-lightbox-cerrar]') : [];
  let ultimoTriggerLightbox = null;

  // Caché en memoria de la sesión para no repetir requests de entregas por entidad
  const cacheEntregas = new Map();

  let mapa = null;
  let capaMarcadores = null;
  let entidadesCargadas = [];
  let entidadActiva = null;
  let ultimoMarcadorFocoId = null;
  let timerSkeletonDetalle = null;
  let solicitudDetalleToken = 0;

  const MESES_LARGO = [
    'enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio',
    'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre'
  ];

  function prefiereMovimientoReducido() {
    return window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  }

  /**
   * Formatea una fecha ISO (YYYY-MM-DD) o texto a formato simple "12 de octubre".
   */
  function formatearFechaEntrega(fechaStr) {
    if (!fechaStr) return '';
    const texto = String(fechaStr).trim();
    const matchIso = /^(\d{4})-(\d{2})-(\d{2})/.exec(texto);
    if (matchIso) {
      const dia = parseInt(matchIso[3], 10);
      const mesIdx = parseInt(matchIso[2], 10) - 1;
      if (mesIdx >= 0 && mesIdx < 12) {
        return `${dia} de ${MESES_LARGO[mesIdx]}`;
      }
    }
    return texto;
  }

  /**
   * Formatea fechaAlta ISO (YYYY-MM-DD o YYYY-MM) a "Se sumó en [mes año]".
   */
  function formatearFechaAlta(fechaAltaStr) {
    if (!fechaAltaStr) return null;
    const texto = String(fechaAltaStr).trim();
    const matchIso = /^(\d{4})-(\d{2})/.exec(texto);
    if (matchIso) {
      const anio = matchIso[1];
      const mesIdx = parseInt(matchIso[2], 10) - 1;
      if (mesIdx >= 0 && mesIdx < 12) {
        return `Se sumó en ${MESES_LARGO[mesIdx]} de ${anio}`;
      }
    }
    return `Se sumó en ${texto}`;
  }

  function inicializarMapa() {
    if (typeof window.L === 'undefined') {
      mostrarErrorInicial('No pudimos inicializar el mapa interactivo.');
      return;
    }

    const sinAnimacion = prefiereMovimientoReducido();
    mapa = window.L.map(canvasEl, {
      center: [-34.622, -58.425],
      zoom: 12,
      minZoom: 4,
      maxZoom: 18,
      zoomControl: true,
      zoomAnimation: !sinAnimacion,
      fadeAnimation: !sinAnimacion,
      markerZoomAnimation: !sinAnimacion
    });

    window.L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener noreferrer">OpenStreetMap</a>'
    }).addTo(mapa);

    capaMarcadores = window.L.layerGroup().addTo(mapa);

    mapa.on('zoomend', () => {
      renderizarMarcadoresYClusters();
      actualizarPosicionPopupDesktop();
    });

    mapa.on('move', () => {
      actualizarPosicionPopupDesktop();
    });

    // Cerrar panel al hacer clic directamente en el fondo del mapa
    mapa.on('click', () => {
      if (!panelEl.hidden) {
        cerrarDetalle(true);
      }
    });
  }

  /**
   * Agrupa entidades cercanas en píxeles según el nivel de zoom actual.
   * El cluster calcula en cliente la cantidad de entidades agrupadas.
   */
  function calcularClusters(entidades) {
    if (!mapa) return [];
    const zoom = mapa.getZoom();
    // En zoom alto (>= 15) mostramos cada pin individualmente
    const radioPx = zoom >= 15 ? 0 : 58;

    if (radioPx === 0) {
      return entidades.map(entidad => ({
        esCluster: false,
        entidades: [entidad],
        lat: entidad.lat,
        lng: entidad.lng
      }));
    }

    const usados = new Set();
    const grupos = [];

    const puntos = entidades.map(entidad => ({
      entidad,
      punto: mapa.latLngToLayerPoint([entidad.lat, entidad.lng])
    }));

    for (let i = 0; i < puntos.length; i++) {
      if (usados.has(i)) continue;
      usados.add(i);

      const miembros = [puntos[i].entidad];
      let sumaLat = puntos[i].entidad.lat;
      let sumaLng = puntos[i].entidad.lng;

      for (let j = i + 1; j < puntos.length; j++) {
        if (usados.has(j)) continue;
        const dx = puntos[i].punto.x - puntos[j].punto.x;
        const dy = puntos[i].punto.y - puntos[j].punto.y;
        const distancia = Math.hypot(dx, dy);

        if (distancia <= radioPx) {
          usados.add(j);
          miembros.push(puntos[j].entidad);
          sumaLat += puntos[j].entidad.lat;
          sumaLng += puntos[j].entidad.lng;
        }
      }

      grupos.push({
        esCluster: miembros.length > 1,
        entidades: miembros,
        lat: sumaLat / miembros.length,
        lng: sumaLng / miembros.length
      });
    }

    return grupos;
  }

  function renderizarMarcadoresYClusters() {
    if (!mapa || !capaMarcadores) return;
    capaMarcadores.clearLayers();

    const grupos = calcularClusters(entidadesCargadas);

    grupos.forEach(grupo => {
      if (grupo.esCluster) {
        const cantidad = grupo.entidades.length;
        const iconoCluster = window.L.divIcon({
          className: 'mapa-div-icon',
          iconSize: [48, 48],
          iconAnchor: [24, 24],
          html: `<button type="button" class="mapa-cluster-btn" aria-label="${cantidad} organizaciones cercanas. Presioná para acercar el mapa">${cantidad}</button>`
        });

        const markerCluster = window.L.marker([grupo.lat, grupo.lng], {
          icon: iconoCluster,
          keyboard: false
        }).addTo(capaMarcadores);

        const elCluster = markerCluster.getElement();
        const btnCluster = elCluster ? elCluster.querySelector('.mapa-cluster-btn') : null;
        if (btnCluster) {
          btnCluster.addEventListener('click', (ev) => {
            ev.stopPropagation();
            const bounds = window.L.latLngBounds(
              grupo.entidades.map(e => [e.lat, e.lng])
            );
            mapa.fitBounds(bounds, {
              padding: [60, 60],
              maxZoom: 16,
              animate: !prefiereMovimientoReducido()
            });
          });
        }
      } else {
        const entidad = grupo.entidades[0];
        const expandido = entidadActiva && String(entidadActiva.id) === String(entidad.id);

        const iconoPin = window.L.divIcon({
          className: 'mapa-div-icon',
          iconSize: [48, 48],
          iconAnchor: [24, 42],
          html: `
            <button type="button"
                    class="mapa-pin-btn"
                    data-entidad-id="${String(entidad.id)}"
                    aria-expanded="${expandido ? 'true' : 'false'}">
              <span class="mapa-pin-core" aria-hidden="true">
                <span class="mapa-pin-dot"></span>
              </span>
            </button>
          `
        });

        const markerPin = window.L.marker([entidad.lat, entidad.lng], {
          icon: iconoPin,
          keyboard: false
        }).addTo(capaMarcadores);

        const elPin = markerPin.getElement();
        const btnPin = elPin ? elPin.querySelector('.mapa-pin-btn') : null;
        if (btnPin) {
          const etiquetaMarcador = entidad.localidad
            ? `${entidad.nombre}, ${entidad.localidad}`
            : entidad.nombre;
          btnPin.setAttribute('aria-label', etiquetaMarcador);

          btnPin.addEventListener('click', (ev) => {
            ev.stopPropagation();
            abrirDetalleEntidad(entidad, btnPin);
          });
        }
      }
    });
  }

  function obtenerBotonMarcadorPorId(entidadId) {
    if (entidadId == null) return null;
    return canvasEl.querySelector(`.mapa-pin-btn[data-entidad-id="${String(entidadId)}"]`);
  }

  function actualizarAtributosExpandido(idActivo) {
    canvasEl.querySelectorAll('.mapa-pin-btn').forEach(btn => {
      const esActivo = idActivo != null && btn.dataset.entidadId === String(idActivo);
      btn.setAttribute('aria-expanded', esActivo ? 'true' : 'false');
    });
  }

  /**
   * En Desktop (>= 768px) posiciona el popup anclado al marcador activo,
   * manteniéndolo dentro de los bordes del contenedor del mapa.
   */
  function actualizarPosicionPopupDesktop() {
    if (!mapa || !entidadActiva || panelEl.hidden) return;
    if (window.innerWidth < 768) {
      panelEl.style.left = '';
      panelEl.style.top = '';
      return;
    }

    const pt = mapa.latLngToContainerPoint([entidadActiva.lat, entidadActiva.lng]);
    const rectContenedor = contenedor.getBoundingClientRect();
    const anchoPanel = panelEl.offsetWidth || 360;
    const altoPanel = panelEl.offsetHeight || 280;
    const margen = 16;

    // Intentamos ubicarlo a la derecha del pin; si no entra, a la izquierda
    let left = pt.x + 28;
    if (left + anchoPanel + margen > rectContenedor.width) {
      left = pt.x - anchoPanel - 28;
    }
    left = Math.max(margen, Math.min(rectContenedor.width - anchoPanel - margen, left));

    let top = pt.y - altoPanel / 2;
    top = Math.max(margen, Math.min(rectContenedor.height - altoPanel - margen, top));

    panelEl.style.left = `${Math.round(left)}px`;
    panelEl.style.top = `${Math.round(top)}px`;
  }

  function ocultarEstadosCuerpoDetalle() {
    if (timerSkeletonDetalle) {
      clearTimeout(timerSkeletonDetalle);
      timerSkeletonDetalle = null;
    }
    skeletonDetalleEl.hidden = true;
    errorDetalleEl.hidden = true;
    contenidoDetalleEl.hidden = true;
    vacioDetalleEl.hidden = true;
  }

  function abrirLightbox({ fotoUrl, alt, titulo, meta }, triggerEl = null) {
    if (!lightboxEl || !lightboxImgEl || !fotoUrl) return;
    ultimoTriggerLightbox = triggerEl;

    lightboxImgEl.src = fotoUrl;
    lightboxImgEl.alt = alt || 'Comprobante de entrega ampliado';

    if (lightboxTituloEl) {
      lightboxTituloEl.textContent = titulo || 'Donación entregada';
    }
    if (lightboxMetaEl) {
      lightboxMetaEl.textContent = meta || '';
      lightboxMetaEl.hidden = !meta;
    }

    lightboxEl.hidden = false;
    document.body.style.overflow = 'hidden';

    const btnCerrar = lightboxEl.querySelector('button[data-lightbox-cerrar]');
    if (btnCerrar) {
      window.requestAnimationFrame(() => btnCerrar.focus());
    }
  }

  function cerrarLightbox(devolverFoco = true) {
    if (!lightboxEl || lightboxEl.hidden) return;
    lightboxEl.hidden = true;
    document.body.style.overflow = '';
    if (lightboxImgEl) lightboxImgEl.src = '';

    if (devolverFoco && ultimoTriggerLightbox && document.contains(ultimoTriggerLightbox)) {
      ultimoTriggerLightbox.focus();
    }
    ultimoTriggerLightbox = null;
  }

  function renderizarDatosDetalle(entidad, detalle) {
    ocultarEstadosCuerpoDetalle();

    const entregas = Array.isArray(detalle?.entregas) ? detalle.entregas.slice(0, 5) : [];

    if (entregas.length === 0) {
      vacioDetalleEl.hidden = false;
      const textoAlta = formatearFechaAlta(entidad.fechaAlta);
      if (textoAlta) {
        fechaAltaEl.textContent = textoAlta;
        fechaAltaEl.hidden = false;
      } else {
        fechaAltaEl.textContent = '';
        fechaAltaEl.hidden = true;
      }
      actualizarPosicionPopupDesktop();
      return;
    }

    listaEntregasEl.replaceChildren();
    entregas.forEach(entrega => {
      const li = document.createElement('li');
      li.className = 'entrega-item';

      if (entrega.fotoUrl) {
        const descripcionTexto = entrega.descripcion || 'Donación entregada';
        const fechaTexto = formatearFechaEntrega(entrega.fecha);
        const altTexto = `Foto de las donaciones entregadas a ${entidad.nombre}`;

        const btnFoto = document.createElement('button');
        btnFoto.type = 'button';
        btnFoto.className = 'entrega-foto-btn';
        btnFoto.setAttribute('aria-label', `Ampliar foto: ${descripcionTexto}`);

        const img = document.createElement('img');
        img.className = 'entrega-foto';
        img.src = entrega.fotoUrl;
        img.alt = altTexto;
        img.width = 52;
        img.height = 52;
        img.loading = 'lazy';
        img.decoding = 'async';

        btnFoto.appendChild(img);
        btnFoto.addEventListener('click', (ev) => {
          ev.stopPropagation();
          const metaTexto = [entidad.nombre, fechaTexto].filter(Boolean).join(' · ');
          abrirLightbox({
            fotoUrl: entrega.fotoUrl,
            alt: altTexto,
            titulo: descripcionTexto,
            meta: metaTexto
          }, btnFoto);
        });

        li.appendChild(btnFoto);
      }

      const infoDiv = document.createElement('div');
      infoDiv.className = 'entrega-info';

      const descP = document.createElement('p');
      descP.className = 'entrega-descripcion';
      descP.textContent = entrega.descripcion || 'Donación entregada';

      const fechaP = document.createElement('p');
      fechaP.className = 'entrega-fecha';
      fechaP.textContent = formatearFechaEntrega(entrega.fecha);

      infoDiv.append(descP, fechaP);
      li.appendChild(infoDiv);
      listaEntregasEl.appendChild(li);
    });

    hayMasEl.hidden = !detalle?.hayMas;
    contenidoDetalleEl.hidden = false;
    actualizarPosicionPopupDesktop();
  }

  async function cargarEntregasDeEntidad(entidad) {
    const idKey = String(entidad.id);

    // Si ya está en caché de sesión, renderizar de inmediato sin nuevo request
    if (cacheEntregas.has(idKey)) {
      renderizarDatosDetalle(entidad, cacheEntregas.get(idKey));
      return;
    }

    ocultarEstadosCuerpoDetalle();
    const tokenActual = ++solicitudDetalleToken;

    // Mostrar skeleton solo si la petición demora más de 300 ms
    timerSkeletonDetalle = window.setTimeout(() => {
      if (tokenActual === solicitudDetalleToken) {
        skeletonDetalleEl.hidden = false;
        actualizarPosicionPopupDesktop();
      }
    }, 300);

    try {
      const respuesta = await fetch(
        `${apiEntregasBase}/${encodeURIComponent(entidad.id)}/entregas?limit=5`,
        { headers: { Accept: 'application/json' } }
      );

      if (tokenActual !== solicitudDetalleToken) return;

      if (!respuesta.ok) {
        throw new Error('Error al consultar entregas');
      }

      const data = await respuesta.json();
      if (tokenActual !== solicitudDetalleToken) return;

      cacheEntregas.set(idKey, data);
      renderizarDatosDetalle(entidad, data);
    } catch (_err) {
      if (tokenActual !== solicitudDetalleToken) return;
      ocultarEstadosCuerpoDetalle();
      errorDetalleEl.hidden = false;
      actualizarPosicionPopupDesktop();
    }
  }

  function abrirDetalleEntidad(entidad, _botonMarcador) {
    entidadActiva = entidad;
    ultimoMarcadorFocoId = entidad.id;
    actualizarAtributosExpandido(entidad.id);

    tituloEl.textContent = entidad.nombre || 'Organización';

    const ubicacionTexto = (entidad.direccion && String(entidad.direccion).trim())
      ? String(entidad.direccion).trim()
      : (entidad.localidad && String(entidad.localidad).trim() ? String(entidad.localidad).trim() : '');

    if (ubicacionTexto) {
      localidadEl.textContent = ubicacionTexto;
      localidadEl.hidden = false;
    } else {
      localidadEl.textContent = '';
      localidadEl.hidden = true;
    }

    backdropEl.hidden = window.innerWidth >= 768;
    panelEl.hidden = false;

    actualizarPosicionPopupDesktop();

    // Al abrir, el foco va al encabezado del popup / panel
    window.requestAnimationFrame(() => {
      tituloEl.focus();
    });

    cargarEntregasDeEntidad(entidad);
  }

  function cerrarDetalle(devolverFoco = true) {
    if (panelEl.hidden) return;
    solicitudDetalleToken++;
    ocultarEstadosCuerpoDetalle();

    panelEl.hidden = true;
    backdropEl.hidden = true;

    const idParaFoco = ultimoMarcadorFocoId;
    entidadActiva = null;
    actualizarAtributosExpandido(null);

    if (devolverFoco && idParaFoco != null) {
      const btnMarcador = obtenerBotonMarcadorPorId(idParaFoco);
      if (btnMarcador) {
        btnMarcador.focus();
      }
    }
  }

  function mostrarErrorInicial(mensaje) {
    skeletonMapaEl.hidden = true;
    if (mensaje) {
      toastErrorTextoEl.textContent = mensaje;
    }
    toastErrorEl.hidden = false;
  }

  async function cargarEntidadesIniciales() {
    toastErrorEl.hidden = true;
    skeletonMapaEl.hidden = false;

    try {
      const respuesta = await fetch(apiUrlEntidades, {
        headers: { Accept: 'application/json' }
      });

      if (!respuesta.ok) {
        throw new Error('Respuesta no satisfactoria');
      }

      const lista = await respuesta.json();
      entidadesCargadas = (Array.isArray(lista) ? lista : []).filter(
        item => item && Number.isFinite(Number(item.lat)) && Number.isFinite(Number(item.lng))
      ).map(item => ({
        id: item.id,
        nombre: item.nombre || 'Organización comunitaria',
        direccion: item.direccion || '',
        localidad: item.localidad || '',
        lat: Number(item.lat),
        lng: Number(item.lng),
        fechaAlta: item.fechaAlta || null
      }));

      skeletonMapaEl.hidden = true;

      if (entidadesCargadas.length > 0 && mapa) {
        const bounds = window.L.latLngBounds(
          entidadesCargadas.map(e => [e.lat, e.lng])
        );
        mapa.fitBounds(bounds, {
          padding: [48, 48],
          maxZoom: 13,
          animate: !prefiereMovimientoReducido()
        });
      }

      renderizarMarcadoresYClusters();

      if (anuncioEl) {
        anuncioEl.textContent = `${entidadesCargadas.length} organizaciones cargadas en el mapa.`;
      }
    } catch (_error) {
      mostrarErrorInicial('No pudimos cargar las organizaciones en este momento.');
    }
  }

  // Eventos de cierre y reintento
  btnCerrarEl?.addEventListener('click', () => cerrarDetalle(true));
  backdropEl?.addEventListener('click', () => cerrarDetalle(true));

  btnReintentarMapaEl?.addEventListener('click', () => {
    cargarEntidadesIniciales();
  });

  btnReintentarDetalleEl?.addEventListener('click', () => {
    if (entidadActiva) {
      cargarEntregasDeEntidad(entidadActiva);
    }
  });

  lightboxCerrarBtns.forEach(btn => {
    btn.addEventListener('click', () => cerrarLightbox(true));
  });

  document.addEventListener('keydown', (ev) => {
    if (ev.key === 'Escape') {
      if (lightboxEl && !lightboxEl.hidden) {
        ev.preventDefault();
        cerrarLightbox(true);
        return;
      }
      if (!panelEl.hidden) {
        ev.preventDefault();
        cerrarDetalle(true);
      }
    }
  });

  // Cerrar al hacer clic/toque fuera del panel y fuera de un marcador
  document.addEventListener('pointerdown', (ev) => {
    if (panelEl.hidden) return;
    const target = ev.target;
    if (panelEl.contains(target)) return;
    if (target.closest && target.closest('.mapa-pin-btn, .mapa-cluster-btn')) return;
    if (contenedor.contains(target)) {
      cerrarDetalle(true);
    }
  });

  window.addEventListener('resize', () => {
    if (!panelEl.hidden) {
      backdropEl.hidden = window.innerWidth >= 768;
      actualizarPosicionPopupDesktop();
    }
  });

  inicializarMapa();
  cargarEntidadesIniciales();
})();
