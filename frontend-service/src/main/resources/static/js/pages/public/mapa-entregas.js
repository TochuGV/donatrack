function initMapaEntregas() {
  const contenedor = document.getElementById('mapa-entregas-leaflet');
  if (!contenedor || typeof window.L === 'undefined') return;

  let entidades = window.ENTIDADES_MAPA_ENTREGAS;
  if (!Array.isArray(entidades)) {
    const domCards = document.querySelectorAll('[data-entidad-mapa]');
    entidades = Array.from(domCards).map(el => ({
      id: el.dataset.id,
      nombre: el.dataset.nombre,
      tieneUbicacion: el.dataset.tieneUbicacion === 'true',
      latitud: el.dataset.latitud != null ? Number(el.dataset.latitud) : null,
      longitud: el.dataset.longitud != null ? Number(el.dataset.longitud) : null
    }));
  }

  const mapa = L.map(contenedor, {
    center: [-34.6037, -58.3816],
    zoom: 12,
    zoomControl: false
  });

  L.control.zoom({
    position: 'bottomright',
    zoomInTitle: 'Acercar mapa',
    zoomOutTitle: 'Alejar mapa'
  }).addTo(mapa);

  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener noreferrer">OpenStreetMap</a>'
  }).addTo(mapa);

  const filtradas = (entidades || []).filter(e =>
    e && e.tieneUbicacion && Number.isFinite(Number(e.latitud)) && Number.isFinite(Number(e.longitud))
  );

  const puntos = [];
  filtradas.forEach(entidad => {
    const lat = Number(entidad.latitud);
    const lng = Number(entidad.longitud);
    puntos.push([lat, lng]);

    const nombreSeguro = String(entidad.nombre || 'Entidad beneficiaria')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');

    const icono = L.divIcon({
      className: 'mapa-entregas-div-icon',
      html: `<a href="#entidad-${entidad.id}" class="map-marker map-entidad-marker" aria-label="Ver información de ${nombreSeguro}">
               <span class="map-marker-dot" aria-hidden="true"></span>
               <span class="map-marker-label">${nombreSeguro}</span>
             </a>`,
      iconSize: [0, 0],
      iconAnchor: [0, 0]
    });

    L.marker([lat, lng], { icon: icono, keyboard: false }).addTo(mapa);
  });

  if (puntos.length > 0) {
    mapa.fitBounds(L.latLngBounds(puntos), { padding: [40, 40], maxZoom: 15 });
  }
}

if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', initMapaEntregas);
} else {
  initMapaEntregas();
}
