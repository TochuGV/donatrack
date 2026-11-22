import { UICore } from '../core/ui-core.js';
(() => {
  'use strict';

  const DEPOSITO_COORDENADAS = { latitud: -34.5986, longitud: -58.42015 };
  const CENTRO_INICIAL = [-34.6037, -58.3816];
  const ZOOM_INICIAL = 12;
  // Paleta de colores de rutas
  const COLORES_RUTA = ['#2563EB', '#7C3AED', '#059669', '#EA580C'];
  const DURACION_ANIMACION_MS = 5400;

  function escaparHtml(str) {
    if (!str) return '';
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function esperarL() {
    if (typeof window.L !== 'undefined') {
      return Promise.resolve(window.L);
    }
    return new Promise(resolve => {
      const check = setInterval(() => {
        if (typeof window.L !== 'undefined') {
          clearInterval(check);
          resolve(window.L);
        }
      }, 50);
      setTimeout(() => {
        clearInterval(check);
        resolve(window.L);
      }, 4000);
    });
  }

  document.querySelectorAll('[data-mapa-viajes]').forEach(contenedorMapa => {
    let url = contenedorMapa.dataset.url;

    const header = contenedorMapa.querySelector('[data-mapa-header]');
    const canvas = contenedorMapa.querySelector('[data-mapa-canvas]');
    const leyenda = contenedorMapa.querySelector('[data-mapa-leyenda]');
    const contenedorLeaflet = contenedorMapa.querySelector('[data-mapa-leaflet]') || canvas;
    const resumen = contenedorMapa.querySelector('[data-mapa-resumen]');
    const vacio = contenedorMapa.querySelector('[data-mapa-vacio]');
    const modal = contenedorMapa.querySelector('.modal');

    let mapaLeaflet = null;
    let capaDeposito = null;
    let capaRutas = null;
    let capaParadas = null;
    let capaCamiones = null;

    // Registro de marcadores activos de camiones por ID de viaje:
    // id -> { marker, animFrameId, latActual, lngActual, viaje }
    const marcadoresCamiones = new Map();

    let consultando = false;
    let viajeSeleccionadoId = null;
    let intervaloPolling = null;
    let requiereEncuadre = true;
    let ultimosPuntosEncuadre = [];

    function coordenadas(ubicacion) {
      if (ubicacion == null || ubicacion.latitud == null || ubicacion.longitud == null) return null;
      const latitud = Number(ubicacion.latitud);
      const longitud = Number(ubicacion.longitud);
      return Number.isFinite(latitud) && Number.isFinite(longitud) ? { latitud, longitud } : null;
    }

    function coordenadasViaje(viaje) {
      return coordenadas(viaje.ubicacionActual);
    }

    function paradasDelViaje(viaje) {
      const paradasRuta = [...(viaje.ruta?.paradas || [])]
        .sort((a, b) => (a.numero ?? Number.MAX_SAFE_INTEGER) - (b.numero ?? Number.MAX_SAFE_INTEGER));
      const ubicaciones = viaje.ubicacionesParadas || [];

      const paradasCrudas = paradasRuta.length === 0
        ? ubicaciones.map((ubicacion, indice) => ({
            ubicacion: coordenadas(ubicacion),
            nombre: `Parada ${indice + 1}`
          })).filter(parada => parada.ubicacion)
        : paradasRuta.map((parada, indice) => {
            const entrega = parada.entregaAsociada;
            const ubicacion = coordenadas(entrega?.ubicacion) || coordenadas(ubicaciones[indice]);
            const entidad = entrega?.donaciones
              ?.map(donacion => donacion.contactoEntidad?.alias)
              .find(Boolean);
            return {
              ubicacion,
              nombre: entidad || `Parada ${indice + 1}`
            };
          }).filter(parada => parada.ubicacion);

      // Agrupar paradas con las mismas coordenadas para evitar marcadores superpuestos (ej. 3, 4, 6, 8, 9)
      const agrupadas = [];
      const indicePorCoord = new Map();
      paradasCrudas.forEach(parada => {
        const clave = `${parada.ubicacion.latitud.toFixed(6)},${parada.ubicacion.longitud.toFixed(6)}`;
        if (indicePorCoord.has(clave)) {
          const existente = agrupadas[indicePorCoord.get(clave)];
          existente.cantidad += 1;
        } else {
          indicePorCoord.set(clave, agrupadas.length);
          agrupadas.push({
            ubicacion: parada.ubicacion,
            nombreBase: parada.nombre,
            cantidad: 1
          });
        }
      });

      return agrupadas.map((item, indice) => ({
        ubicacion: item.ubicacion,
        nombre: item.cantidad > 1 ? `${item.nombreBase} (${item.cantidad} entregas)` : item.nombreBase,
        orden: indice + 1
      }));
    }

    function textoUbicacion(viaje) {
      const ubicacion = coordenadasViaje(viaje);
      return ubicacion
        ? `${ubicacion.latitud.toFixed(4)}, ${ubicacion.longitud.toFixed(4)}`
        : 'Ubicación no disponible';
    }

    function textoFecha(fecha) {
      if (!fecha) return 'Sin actualizar';
      const valor = new Date(fecha);
      return Number.isNaN(valor.getTime())
        ? fecha
        : valor.toLocaleString('es-AR', { dateStyle: 'short', timeStyle: 'short' });
    }

    async function inicializarLeaflet() {
      if (mapaLeaflet || !contenedorLeaflet) return;
      await esperarL();
      if (typeof window.L === 'undefined' || mapaLeaflet) return;

      mapaLeaflet = L.map(contenedorLeaflet, {
        center: CENTRO_INICIAL,
        zoom: ZOOM_INICIAL,
        zoomControl: false,
        attributionControl: true
      });

      L.control.zoom({
        position: 'bottomright',
        zoomInTitle: 'Acercar mapa',
        zoomOutTitle: 'Alejar mapa'
      }).addTo(mapaLeaflet);

      L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener noreferrer">OpenStreetMap</a>'
      }).addTo(mapaLeaflet);

      capaRutas = L.layerGroup().addTo(mapaLeaflet);
      capaDeposito = L.layerGroup().addTo(mapaLeaflet);
      capaParadas = L.layerGroup().addTo(mapaLeaflet);
      capaCamiones = L.layerGroup().addTo(mapaLeaflet);

      // Observar cambios de tamaño del contenedor (ej. al estabilizar CSS Grid o al abrir la pestaña oculta #panel-monitoreo en Admin)
      if (typeof ResizeObserver !== 'undefined' && canvas) {
        let anchoPrevio = canvas.offsetWidth;
        const observer = new ResizeObserver(() => {
          const anchoActual = canvas.offsetWidth;
          if (anchoActual > 0 && mapaLeaflet) {
            mapaLeaflet.invalidateSize({ animate: false });
            if (anchoPrevio === 0) {
              if (ultimosPuntosEncuadre.length > 0) {
                encuadrarMapa(ultimosPuntosEncuadre);
              }
              actualizarViajes();
            }
          }
          anchoPrevio = anchoActual;
        });
        observer.observe(canvas);
      }
    }

    function dibujarDeposito(visible) {
      if (!capaDeposito) return;
      capaDeposito.clearLayers();
      if (!visible) return;

      const iconoDeposito = L.divIcon({
        className: 'mapa-viajes-div-icon',
        html: `
          <span class="mapa-viajes-deposito" aria-label="Depósito central">
            <span class="mapa-viajes-deposito-punto"></span>
            <span class="mapa-viajes-deposito-etiqueta">Depósito</span>
          </span>
        `,
        iconSize: [0, 0],
        iconAnchor: [0, 0]
      });

      L.marker([DEPOSITO_COORDENADAS.latitud, DEPOSITO_COORDENADAS.longitud], {
        icon: iconoDeposito,
        interactive: false,
        keyboard: false
      }).addTo(capaDeposito);
    }

    function dibujarRutasYParadas(viajesConColor) {
      if (!capaRutas || !capaParadas) return;
      capaRutas.clearLayers();
      capaParadas.clearLayers();

      viajesConColor.forEach(({ viaje, color }) => {
        const paradas = paradasDelViaje(viaje);
        if (paradas.length === 0) return;

        const coordenadasPolilinea = [
          [DEPOSITO_COORDENADAS.latitud, DEPOSITO_COORDENADAS.longitud],
          ...paradas.map(p => [p.ubicacion.latitud, p.ubicacion.longitud])
        ];

        // Polilínea de sombra oscura para contraste sobre calles
        L.polyline(coordenadasPolilinea, {
          color: '#0B0F19',
          weight: 6,
          opacity: 0.75,
          interactive: false
        }).addTo(capaRutas);

        // Polilínea principal del recorrido
        L.polyline(coordenadasPolilinea, {
          color,
          weight: 3.5,
          opacity: 0.92,
          dashArray: '8, 6',
          lineCap: 'round',
          lineJoin: 'round',
          interactive: false
        }).addTo(capaRutas);

        paradas.forEach(parada => {
          const iconoParada = L.divIcon({
            className: 'mapa-viajes-div-icon',
            html: `
              <span class="mapa-viajes-parada">
                <span class="mapa-viajes-punto-parada">${parada.orden}</span>
                <span class="mapa-viajes-etiqueta-parada">${escaparHtml(parada.nombre)}</span>
              </span>
            `,
            iconSize: [0, 0],
            iconAnchor: [0, 0]
          });

          L.marker([parada.ubicacion.latitud, parada.ubicacion.longitud], {
            icon: iconoParada,
            interactive: false,
            keyboard: false
          }).addTo(capaParadas);
        });
      });
    }

    function animarMovimientoCamion(registro, destinoLat, destinoLng) {
      if (registro.animFrameId) {
        window.cancelAnimationFrame(registro.animFrameId);
        registro.animFrameId = null;
      }

      const origenLat = registro.latActual;
      const origenLng = registro.lngActual;
      const deltaLat = destinoLat - origenLat;
      const deltaLng = destinoLng - origenLng;

      // Si el cambio es despreciable, actualizamos directo
      if (Math.hypot(deltaLat, deltaLng) < 0.00001) {
        registro.latActual = destinoLat;
        registro.lngActual = destinoLng;
        registro.marker.setLatLng([destinoLat, destinoLng]);
        return;
      }

      const inicio = performance.now();

      function paso(ahora) {
        const transcurrido = ahora - inicio;
        const progreso = Math.min(1, transcurrido / DURACION_ANIMACION_MS);
        // Cubic ease-out equivalente a cubic-bezier(0.22, 1, 0.36, 1)
        const ease = 1 - Math.pow(1 - progreso, 3);

        const latInterpolada = origenLat + deltaLat * ease;
        const lngInterpolada = origenLng + deltaLng * ease;

        registro.latActual = latInterpolada;
        registro.lngActual = lngInterpolada;
        registro.marker.setLatLng([latInterpolada, lngInterpolada]);

        if (progreso < 1) {
          registro.animFrameId = window.requestAnimationFrame(paso);
        } else {
          registro.animFrameId = null;
        }
      }

      registro.animFrameId = window.requestAnimationFrame(paso);
    }

    function crearOActualizarMarcadorCamion(viaje) {
      if (!capaCamiones) return null;

      const id = String(viaje.id);
      const camion = viaje.ruta?.camionAsociado;
      const patente = camion?.patente || 'Camión';
      const ubicacion = coordenadasViaje(viaje) || DEPOSITO_COORDENADAS;

      let registro = marcadoresCamiones.get(id);

      if (!registro) {
        const iconoCamion = L.divIcon({
          className: 'mapa-viajes-div-icon',
          html: `
            <button type="button"
                    class="map-marker mapa-viajes-marcador"
                    data-mapa-marcador
                    data-viaje-id="${escaparHtml(id)}"
                    aria-label="Ver el viaje del camión ${escaparHtml(patente)}">
              <span class="map-marker-dot"></span>
              <span class="map-marker-label">${escaparHtml(patente)}</span>
            </button>
          `,
          iconSize: [0, 0],
          iconAnchor: [0, 0]
        });

        const marker = L.marker([ubicacion.latitud, ubicacion.longitud], {
          icon: iconoCamion,
          keyboard: false,
          zIndexOffset: 500
        });

        registro = {
          marker,
          animFrameId: null,
          latActual: ubicacion.latitud,
          lngActual: ubicacion.longitud,
          viaje
        };

        marker.on('click', () => {
          const viajeActual = registro.viaje;
          viajeSeleccionadoId = String(viajeActual.id);
          mostrarDetalle(viajeActual);
          const btnEl = marker.getElement()?.querySelector('[data-mapa-marcador]') || canvas;
          UICore.abrirModal(modal, btnEl);
        });

        marker.addTo(capaCamiones);
        marcadoresCamiones.set(id, registro);
      } else {
        registro.viaje = viaje;
        const labelEl = registro.marker.getElement()?.querySelector('.map-marker-label');
        if (labelEl && labelEl.textContent !== patente) {
          labelEl.textContent = patente;
        }
        animarMovimientoCamion(registro, ubicacion.latitud, ubicacion.longitud);
      }

      return registro;
    }

    function encuadrarMapa(puntos) {
      if (!mapaLeaflet || !puntos || puntos.length === 0) return;
      if (canvas && canvas.offsetWidth === 0) return;

      const bounds = L.latLngBounds(puntos);
      if (bounds.isValid()) {
        mapaLeaflet.fitBounds(bounds, {
          padding: [42, 42],
          maxZoom: 15,
          animate: true
        });
      }
    }

    function mostrarDetalle(viaje) {
      if (!modal) return;
      const camion = viaje.ruta?.camionAsociado;
      const chofer = camion?.chofer;
      const ruta = viaje.ruta;
      const distancia = ruta?.distancia?.valor == null
        ? 'No informada'
        : `${(Number(ruta.distancia.valor) / 1000).toFixed(1)} km`;
      const duracion = ruta?.duracionEnMinutos == null
        ? 'No informada'
        : `${ruta.duracionEnMinutos} min`;

      modal.querySelector('[data-detalle-titulo]').textContent = `Camión ${camion?.patente || 'sin patente'}`;
      modal.querySelector('[data-detalle-chofer]').textContent = chofer
        ? `Chofer: ${chofer.nombre} ${chofer.apellido}`
        : 'Chofer no informado';
      modal.querySelector('[data-detalle-estado]').textContent = viaje.activo ? 'En traslado' : 'Inactivo';
      modal.querySelector('[data-detalle-ruta]').textContent =
        `${ruta?.paradas?.length || 0} paradas`;
      modal.querySelector('[data-detalle-duracion]').textContent = `${distancia} · ${duracion}`;
      modal.querySelector('[data-detalle-ubicacion]').textContent = textoUbicacion(viaje);
      modal.querySelector('[data-detalle-actualizacion]').textContent = textoFecha(viaje.fechaUltimaActualizacion);
    }

    async function renderizar(viajes) {
      const viajesActivos = (viajes || []).filter(viaje => viaje.activo && (viaje.ruta?.camionAsociado || viaje.ubicacionActual));
      const hayViajes = viajesActivos.length > 0;

      canvas.classList.remove('map-canvas--cargando');
      canvas.hidden = !hayViajes;
      if (vacio) vacio.hidden = hayViajes;
      if (header) header.hidden = !hayViajes;
      if (leyenda) leyenda.hidden = !hayViajes;

      if (resumen) {
        resumen.textContent = viajesActivos.length === 1
          ? '1 camión transmitiendo ubicación.'
          : `${viajesActivos.length} camiones transmitiendo ubicación.`;
      }

      if (intervaloPolling === null) {
        intervaloPolling = window.setInterval(actualizarViajes, 6000);
      }

      if (!hayViajes) {
        marcadoresCamiones.forEach((registro) => {
          if (registro.animFrameId) {
            window.cancelAnimationFrame(registro.animFrameId);
          }
        });
        marcadoresCamiones.clear();
        capaCamiones?.clearLayers();
        capaRutas?.clearLayers();
        capaParadas?.clearLayers();
        capaDeposito?.clearLayers();
        return;
      }

      await inicializarLeaflet();
      if (!mapaLeaflet) return;

      window.requestAnimationFrame(() => {
        if (mapaLeaflet && canvas && canvas.offsetWidth > 0) {
          mapaLeaflet.invalidateSize({ animate: false });
        }
      });

      if (marcadoresCamiones.size === 0 && viajesActivos.length > 0) {
        requiereEncuadre = true;
      }

      // Eliminar marcadores de viajes que ya finalizaron o no están en la página actual
      const activosIds = new Set(viajesActivos.map(viaje => String(viaje.id)));
      marcadoresCamiones.forEach((registro, id) => {
        if (activosIds.has(id)) return;
        if (registro.animFrameId) {
          window.cancelAnimationFrame(registro.animFrameId);
        }
        capaCamiones?.removeLayer(registro.marker);
        marcadoresCamiones.delete(id);
      });

      const viajesConColor = viajesActivos.map((viaje, indice) => ({
        viaje,
        color: COLORES_RUTA[indice % COLORES_RUTA.length]
      }));

      dibujarDeposito(viajesActivos.length > 0);
      dibujarRutasYParadas(viajesConColor);

      const puntosEncuadre = [];
      if (viajesActivos.length > 0) {
        puntosEncuadre.push([DEPOSITO_COORDENADAS.latitud, DEPOSITO_COORDENADAS.longitud]);
      }

      viajesActivos.forEach(viaje => {
        crearOActualizarMarcadorCamion(viaje);
        const ubCamion = coordenadasViaje(viaje);
        if (ubCamion) {
          puntosEncuadre.push([ubCamion.latitud, ubCamion.longitud]);
        }
        paradasDelViaje(viaje).forEach(parada => {
          puntosEncuadre.push([parada.ubicacion.latitud, parada.ubicacion.longitud]);
        });
      });

      ultimosPuntosEncuadre = puntosEncuadre;
      if (requiereEncuadre && puntosEncuadre.length > 0 && (!canvas || canvas.offsetWidth > 0)) {
        encuadrarMapa(puntosEncuadre);
        requiereEncuadre = false;
      }

      const viajesPorId = new Map(viajesActivos.map(viaje => [String(viaje.id), viaje]));

      // Actualizar en vivo el modal si está abierto
      if (viajeSeleccionadoId) {
        if (viajesPorId.has(viajeSeleccionadoId)) {
          mostrarDetalle(viajesPorId.get(viajeSeleccionadoId));
        } else {
          UICore.cerrarModal(modal);
          viajeSeleccionadoId = null;
        }
      }

      // Si cambió el conjunto de viajes activos respecto a las filas de la tabla inferior, refrescar el fragmento HTMX
      const filasDom = Array.from(document.querySelectorAll('[data-viaje-fila]'));
      const idsFilasDom = new Set(filasDom.map(fila => String(fila.dataset.viajeFila)));
      const cambioConjuntoViajes = idsFilasDom.size !== activosIds.size ||
        Array.from(activosIds).some(id => !idsFilasDom.has(id));
      const seccionTabla = document.querySelector('[data-mapa-api-url]');
      if (cambioConjuntoViajes && seccionTabla && window.htmx && seccionTabla.dataset.mapaApiUrl) {
        let endpointFragmento = '/admin/gestion-camiones/fragmento-viajes';
        if (window.location.pathname.includes('/donante')) {
          endpointFragmento = '/donantes/mapa-seguimiento/fragmento-envios';
        } else if (window.location.pathname.includes('/entidad')) {
          endpointFragmento = '/entidades-beneficiarias/mapa-seguimiento/fragmento-envios';
        }
        const urlFragmento = seccionTabla.dataset.mapaApiUrl.replace('/api/mapa-viajes', endpointFragmento);
        if (urlFragmento !== seccionTabla.dataset.mapaApiUrl) {
          window.htmx.ajax('GET', urlFragmento, { target: seccionTabla, swap: 'outerHTML' });
        }
      }

      // Actualizar en vivo las celdas de la tabla inferior durante la simulación
      filasDom.forEach(fila => {
        const viaje = viajesPorId.get(fila.dataset.viajeFila);
        if (!viaje) return;
        const ubicacion = fila.querySelector('[data-ubicacion-viaje]');
        const actualizacion = fila.querySelector('[data-actualizacion-viaje]');
        if (ubicacion) ubicacion.textContent = textoUbicacion(viaje);
        if (actualizacion) actualizacion.textContent = textoFecha(viaje.fechaUltimaActualizacion);
      });

      document.dispatchEvent(new CustomEvent('mapa-viajes:actualizado', { detail: viajesActivos }));
    }

    async function actualizarViajes() {
      if (consultando || !url) return;
      consultando = true;
      try {
        const respuesta = await fetch(url, { headers: { Accept: 'application/json' } });
        if (!respuesta.ok) {
          if (resumen) resumen.textContent = 'No se pudieron consultar los viajes activos.';
          return;
        }

        const data = await respuesta.json();
        const arrayViajes = data.content ? data.content : data;
        renderizar(arrayViajes);
      } catch (error) {
        if (resumen) resumen.textContent = error.message || 'No se pudo actualizar la ubicación.';
      } finally {
        consultando = false;
      }
    }

    function enlazarBotonesTabla() {
      document.querySelectorAll('[data-viaje-link]').forEach(enlace => {
        if (enlace.dataset.inicializado) return;

        enlace.addEventListener('click', () => {
          const idViaje = String(enlace.dataset.viajeLink);
          const registro = marcadoresCamiones.get(idViaje);
          if (registro && mapaLeaflet) {
            mapaLeaflet.flyTo([registro.latActual, registro.lngActual], Math.max(mapaLeaflet.getZoom(), 14), {
              duration: 0.6
            });
            viajeSeleccionadoId = idViaje;
            mostrarDetalle(registro.viaje);
            UICore.abrirModal(modal, enlace);
          }
        });
        enlace.dataset.inicializado = 'true';
      });
    }

    // Sincronización con paginación HTMX de la tabla inferior
    document.body.addEventListener('htmx:load', function () {
      enlazarBotonesTabla();

      const seccionTabla = document.querySelector('[data-mapa-api-url]');
      if (seccionTabla && seccionTabla.dataset.mapaApiUrl) {
        const nuevaUrl = seccionTabla.dataset.mapaApiUrl;
        if (url !== nuevaUrl) {
          url = nuevaUrl;
          requiereEncuadre = true;
          actualizarViajes();
        }
      }
    });

    // Invalidar tamaño si cambia de pestaña (ej. al abrir Monitoreo en Admin)
    document.querySelectorAll('.tab-nav-btn').forEach(btn => {
      btn.addEventListener('click', () => {
        window.requestAnimationFrame(() => {
          if (canvas && !canvas.hidden && canvas.offsetWidth > 0 && mapaLeaflet) {
            mapaLeaflet.invalidateSize({ animate: false });
            if (ultimosPuntosEncuadre.length > 0) {
              encuadrarMapa(ultimosPuntosEncuadre);
            }
          }
        });
      });
    });

    enlazarBotonesTabla();
    actualizarViajes();
  });

})();
