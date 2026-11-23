document.addEventListener('DOMContentLoaded', function () {
      const selectAnio = document.getElementById('select-anio');
      const selectMes = document.getElementById('select-mes');
      const formFiltros = document.getElementById('form-ranking-filtros');
      const scriptData = document.getElementById('registros-data');

      const nombresMeses = {
        1: 'Enero', 2: 'Febrero', 3: 'Marzo', 4: 'Abril',
        5: 'Mayo', 6: 'Junio', 7: 'Julio', 8: 'Agosto',
        9: 'Septiembre', 10: 'Octubre', 11: 'Noviembre', 12: 'Diciembre'
      };

      let registros = [];
      if (scriptData) {
        try {
          registros = JSON.parse(scriptData.textContent || '[]');
        } catch (e) {
          console.warn('No se pudo parsear registros-data:', e);
        }
      }

      if (selectAnio && selectMes) {
        selectAnio.addEventListener('change', function () {
          const anioElegido = parseInt(this.value, 10);
          const reg = registros.find(r => r.anio === anioElegido);

          if (reg && Array.isArray(reg.meses)) {
            selectMes.innerHTML = '';
            reg.meses.forEach(m => {
              const opt = document.createElement('option');
              opt.value = m;
              opt.textContent = nombresMeses[m] || ('Mes ' + m);
              if (m === reg.meses[0]) {
                opt.selected = true;
              }
              selectMes.appendChild(opt);
            });
          }
        });
      }

      // -------------------------------------------------------------
      // Navegación Parcial AJAX (Fragment Replacement) & Scroll Contextual
      // -------------------------------------------------------------
      let abortController = null;

      async function cargarRankingAjax(url, { push = true, scroll = false } = {}) {
        if (abortController) {
          abortController.abort();
        }
        abortController = new AbortController();

        const fragmentContainer = document.getElementById('ranking-content-fragment');
        if (fragmentContainer) {
          fragmentContainer.classList.add('is-loading');
        }

        try {
          const resp = await fetch(url, {
            headers: {
              'X-Requested-With': 'XMLHttpRequest'
            },
            signal: abortController.signal
          });

          if (!resp.ok) {
            console.warn('Fallback a recarga tradicional tras error HTTP status:', resp.status);
            window.location.href = url;
            return;
          }

          const htmlFragment = await resp.text();
          const currentContainer = document.getElementById('ranking-content-fragment');
          if (currentContainer) {
            currentContainer.outerHTML = htmlFragment;
          }

          if (push) {
            window.history.pushState(null, '', url);
          }

          if (scroll) {
            const tableTarget = document.querySelector('.ranking-table-container') || document.getElementById('ranking-content-fragment');
            if (tableTarget) {
              tableTarget.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
          }
        } catch (err) {
          if (err.name !== 'AbortError') {
            console.error('Error al cargar ranking vía AJAX:', err);
            window.location.href = url;
          }
        } finally {
          const finalContainer = document.getElementById('ranking-content-fragment');
          if (finalContainer) {
            finalContainer.classList.remove('is-loading');
          }
        }
      }

      // 1. Filtrado/Búsqueda por formulario (sin scroll para mantener foco en selectores)
      if (formFiltros) {
        formFiltros.addEventListener('submit', function (e) {
          e.preventDefault();
          const targetUrl = new URL(formFiltros.action || window.location.href, window.location.origin);
          const formData = new FormData(formFiltros);
          for (const [key, value] of formData.entries()) {
            if (value) {
              targetUrl.searchParams.set(key, value);
            }
          }
          const selectTamano = document.getElementById('tamano-pagina-ranking');
          if (selectTamano && selectTamano.value) {
            targetUrl.searchParams.set('size', selectTamano.value);
          }
          targetUrl.searchParams.set('page', '0');
          cargarRankingAjax(targetUrl.toString(), { push: true, scroll: false });
        });
      }

      // 2. Paginación: delegación de eventos en clics (scroll suave contextual al inicio de la tabla)
      document.addEventListener('click', function (e) {
        const enlace = e.target.closest('#ranking-content-fragment nav[aria-label="Paginación de ranking"] a');
        if (enlace && enlace.href) {
          e.preventDefault();
          cargarRankingAjax(enlace.href, { push: true, scroll: true });
        }
      });

      // 2b. Paginación: cambio en selector de tamaño de página
      document.addEventListener('change', function (e) {
        if (e.target && e.target.id === 'tamano-pagina-ranking') {
          const nuevoTamano = e.target.value;
          const currentUrl = new URL(window.location.href);
          currentUrl.searchParams.set('size', nuevoTamano);
          currentUrl.searchParams.set('page', '0');
          cargarRankingAjax(currentUrl.toString(), { push: true, scroll: false });
        }
      });

      // 3. Sincronización del historial del navegador (Atrás / Adelante)
      window.addEventListener('popstate', function () {
        try {
          const currentUrl = new URL(window.location.href);
          const anioVal = currentUrl.searchParams.get('anio');
          const mesVal = currentUrl.searchParams.get('mes');

          if (anioVal && selectAnio) {
            selectAnio.value = anioVal;
            const anioNum = parseInt(anioVal, 10);
            const reg = registros.find(r => r.anio === anioNum);
            if (reg && Array.isArray(reg.meses) && selectMes) {
              selectMes.innerHTML = '';
              reg.meses.forEach(m => {
                const opt = document.createElement('option');
                opt.value = m;
                opt.textContent = nombresMeses[m] || ('Mes ' + m);
                if (mesVal && parseInt(mesVal, 10) === m) {
                  opt.selected = true;
                }
                selectMes.appendChild(opt);
              });
            }
          } else if (mesVal && selectMes) {
            selectMes.value = mesVal;
          }
        } catch (e) {
          console.warn('Error al sincronizar controles desde popstate:', e);
        }

        cargarRankingAjax(window.location.href, { push: false, scroll: false });
      });
    });
