(() => {
  document.querySelectorAll('[data-mapa-viajes]').forEach(mapa => {
    // 1. Cambiamos a 'let' para poder actualizar la URL al paginar
    let url = mapa.dataset.url;

    const canvas = mapa.querySelector('[data-mapa-canvas]');
    const resumen = mapa.querySelector('[data-mapa-resumen]');
    const vacio = mapa.querySelector('[data-mapa-vacio]');
    const modal = mapa.querySelector('.modal');
    const capaRutas = mapa.querySelector('[data-mapa-rutas]');
    const capaParadas = mapa.querySelector('[data-mapa-paradas]');
    const deposito = mapa.querySelector('[data-mapa-deposito]');
    const depositoCoordenadas = { latitud: -34.3556, longitud: -58.42015 };
    const radioMapaKm = 50;
    const coloresRuta = ['#f8b525', '#5fb65c', '#ff2c6a', '#529bda'];
    const marcadoresExistentes = new Map(
        Array.from(canvas.querySelectorAll('[data-mapa-marcador]'))
            .map(marcador => [marcador.dataset.viajeId, marcador])
    );
    let consultando = false;
    let viajeSeleccionadoId = null;
    let intervaloPolling = null;
    canvas.classList.add('map-canvas--cargando');

    function coordenadas(ubicacion) {
      if (ubicacion == null || ubicacion.latitud == null || ubicacion.longitud == null) return null;
      const latitud = Number(ubicacion.latitud);
      const longitud = Number(ubicacion.longitud);
      return Number.isFinite(latitud) && Number.isFinite(longitud) ? { latitud, longitud } : null;
    }

    function coordenadasViaje(viaje) {
      return coordenadas(viaje.ubicacionActual);
    }

    function coordenadasEnKm(ubicacion) {
      const kmPorGradoLongitud = 111.32 * Math.cos(depositoCoordenadas.latitud * Math.PI / 180);
      return {
        x: (ubicacion.longitud - depositoCoordenadas.longitud) * kmPorGradoLongitud,
        y: (ubicacion.latitud - depositoCoordenadas.latitud) * 111.32
      };
    }

    function paradasDelViaje(viaje) {
      const paradasRuta = viaje.ruta?.paradas || [];
      const ubicaciones = viaje.ubicacionesParadas || [];
      if (paradasRuta.length === 0) {
        return ubicaciones.map((ubicacion, indice) => ({
          ubicacion: coordenadas(ubicacion),
          nombre: `Parada ${indice + 1}`
        })).filter(parada => parada.ubicacion);
      }

      return paradasRuta.map((parada, indice) => {
        const entrega = parada.entregaAsociada;
        const ubicacion = coordenadas(ubicaciones[indice]) || coordenadas(entrega?.ubicacion);
        const entidad = entrega?.donaciones
            ?.map(donacion => donacion.contactoEntidad?.alias)
            .find(Boolean);
        return { ubicacion, nombre: entidad || `Parada ${indice + 1}` };
      }).filter(parada => parada.ubicacion);
    }

    function proyectar(ubicacion, margen = 12) {
      const punto = coordenadasEnKm(ubicacion);
      const limitar = valor => Math.max(margen, Math.min(100 - margen, valor));

      return {
        x: limitar(50 + (punto.x / radioMapaKm) * 38),
        y: limitar(50 - (punto.y / radioMapaKm) * 38)
      };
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

    function posicionarMarcadores(marcadores) {
      marcadores.forEach(({ viaje, boton }) => {
        const posicion = proyectar(coordenadasViaje(viaje) || depositoCoordenadas, 14);
        boton.style.left = `${posicion.x}%`;
        boton.style.top = `${posicion.y}%`;
      });
      if (deposito) {
        const posicionDeposito = proyectar(depositoCoordenadas, 12);
        deposito.style.left = `${posicionDeposito.x}%`;
        deposito.style.top = `${posicionDeposito.y}%`;
      }
    }

    function dibujarRutas(marcadores) {
      capaRutas.replaceChildren();
      capaParadas.replaceChildren();
      marcadores.forEach(({ viaje, color }) => {
        const paradas = paradasDelViaje(viaje);
        if (paradas.length === 0) return;
        const puntos = [depositoCoordenadas, ...paradas.map(parada => parada.ubicacion)]
            .map(punto => proyectar(punto));
        const linea = document.createElementNS('http://www.w3.org/2000/svg', 'polyline');
        linea.setAttribute('points', puntos.map(punto => `${punto.x},${punto.y}`).join(' '));
        linea.setAttribute('class', 'mapa-viajes-linea-ruta');
        linea.setAttribute('stroke', color);
        capaRutas.append(linea);
        paradas.forEach(parada => {
          const posicion = proyectar(parada.ubicacion, 14);
          const punto = document.createElement('span');
          punto.className = 'mapa-viajes-punto-parada';
          punto.style.left = `${posicion.x}%`;
          punto.style.top = `${posicion.y}%`;
          capaParadas.append(punto);

          const etiqueta = document.createElement('span');
          etiqueta.className = 'mapa-viajes-etiqueta-parada';
          etiqueta.style.left = `${posicion.x}%`;
          etiqueta.style.top = `${posicion.y}%`;
          etiqueta.textContent = parada.nombre;
          capaParadas.append(etiqueta);
        });
      });
    }

    function obtenerMarcador(viaje) {
      const id = String(viaje.id);
      let boton = marcadoresExistentes.get(id);
      if (!boton) {
        boton = document.createElement('button');
        boton.type = 'button';
        boton.className = 'map-marker mapa-viajes-marcador';
        boton.dataset.mapaMarcador = '';
        const punto = document.createElement('span');
        punto.className = 'map-marker-dot';
        const patente = document.createElement('span');
        patente.className = 'map-marker-label';
        boton.append(punto, patente);
        canvas.append(boton);
        marcadoresExistentes.set(id, boton);
      }
      const camion = viaje.ruta.camionAsociado;
      boton.dataset.viajeId = id;
      boton._viajeActual = viaje;
      boton.setAttribute('aria-label', `Ver el viaje del camión ${camion.patente || ''}`);
      boton.querySelector('.map-marker-label').textContent = camion.patente || 'Camión';
      if (!boton.dataset.inicializado) {
        boton.addEventListener('click', () => {
          const viajeActual = boton._viajeActual;
          viajeSeleccionadoId = String(viajeActual.id);
          mostrarDetalle(viajeActual);
          window.UICore?.abrirModal(modal, canvas);
        });
        boton.dataset.inicializado = 'true';
      }
      return boton;
    }

    function mostrarDetalle(viaje) {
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

    function renderizar(viajes) {
      const viajesActivos = viajes.filter(viaje => viaje.activo && viaje.ruta?.camionAsociado);
      canvas.classList.remove('map-canvas--cargando');
      vacio.hidden = viajesActivos.length !== 0;
      canvas.classList.toggle('map-canvas--vacio', viajesActivos.length === 0);
      resumen.textContent = viajesActivos.length === 1
          ? '1 camión transmitiendo ubicación.'
          : `${viajesActivos.length} camiones transmitiendo ubicación.`;

      if (viajesActivos.length > 0 && intervaloPolling === null) {
        intervaloPolling = window.setInterval(actualizarViajes, 6000);
      } else if (viajesActivos.length === 0 && intervaloPolling !== null) {
        window.clearInterval(intervaloPolling);
        intervaloPolling = null;
      }

      const activosIds = new Set(viajesActivos.map(viaje => String(viaje.id)));
      marcadoresExistentes.forEach((boton, id) => {
        if (activosIds.has(id)) return;
        boton.remove();
        marcadoresExistentes.delete(id);
      });
      const marcadores = viajesActivos.map((viaje, indice) => ({
        viaje,
        boton: obtenerMarcador(viaje),
        color: coloresRuta[indice % coloresRuta.length]
      }));
      posicionarMarcadores(marcadores);
      dibujarRutas(marcadores);
      const viajesPorId = new Map(viajesActivos.map(viaje => [String(viaje.id), viaje]));

      if (viajeSeleccionadoId) {
        if (viajesPorId.has(viajeSeleccionadoId)) {
          mostrarDetalle(viajesPorId.get(viajeSeleccionadoId));
        } else {
          window.UICore?.cerrarModal(modal);
          viajeSeleccionadoId = null;
        }
      }

      document.querySelectorAll('[data-viaje-fila]').forEach(fila => {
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
      if (consultando) return;
      consultando = true;
      try {
        const respuesta = await fetch(url, { headers: { Accept: 'application/json' } });
        if (!respuesta.ok) {
          resumen.textContent = 'No se pudieron consultar los viajes activos.';
          return;
        }

        const data = await respuesta.json();
        // 2. Soporte para backend paginado: extraemos el array de .content si existe
        const arrayViajes = data.content ? data.content : data;
        renderizar(arrayViajes);

      } catch (error) {
        resumen.textContent = error.message || 'No se pudo actualizar la ubicación.';
      } finally {
        consultando = false;
      }
    }

    // 3. Extraemos la asignación de eventos de la tabla a una función reutilizable
    function enlazarBotonesTabla() {
      document.querySelectorAll('[data-viaje-link]').forEach(enlace => {
        if (enlace.dataset.inicializado) return; // Evita bindear múltiples veces el mismo botón

        enlace.addEventListener('click', () => {
          const marcador = Array.from(canvas.querySelectorAll('[data-mapa-marcador]'))
              .find(elemento => elemento.dataset.viajeId === enlace.dataset.viajeLink);
          marcador?.click();
        });
        enlace.dataset.inicializado = 'true';
      });
    }

    // 4. Escuchador mágico de HTMX: Se ejecuta cada vez que el fragmento de la tabla es reemplazado
    document.body.addEventListener('htmx:load', function() {
      enlazarBotonesTabla(); // Revivimos los botones de la nueva tabla

      const seccionTabla = document.querySelector('[data-mapa-api-url]');
      if (seccionTabla && seccionTabla.dataset.mapaApiUrl) {
        const nuevaUrl = seccionTabla.dataset.mapaApiUrl;

        // Si la URL cambió (cambiaste de página), actualizamos y forzamos un fetch instantáneo
        if (url !== nuevaUrl) {
          url = nuevaUrl;
          actualizarViajes();
        }
      }
    });

    posicionarMarcadores([]);
    dibujarRutas([]);
    enlazarBotonesTabla(); // Bind inicial
    actualizarViajes();    // Fetch inicial
  });
})();