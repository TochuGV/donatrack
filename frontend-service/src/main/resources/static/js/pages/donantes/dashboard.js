const categoriaSelect = document.getElementById('filter-categoria');
  const subcategoriaSelect = document.getElementById('filter-subcategoria');
  const subcategoriasFeedback = document.getElementById('subcategorias-feedback');
  let solicitudSubcategorias = 0;

  categoriaSelect?.addEventListener('change', async () => {
    const categoriaId = categoriaSelect.value;
    const solicitudActual = ++solicitudSubcategorias;
    subcategoriaSelect.replaceChildren(new Option(
            categoriaId ? 'Cargando subcategorías…' : 'Todas', ''
    ));
    subcategoriaSelect.disabled = true;
    subcategoriasFeedback.textContent = categoriaId ? 'Cargando subcategorías.' : '';
    if (!categoriaId) return;

    try {
      const respuesta = await fetch(
              `/donantes/subcategorias?categoriaId=${encodeURIComponent(categoriaId)}`,
              { headers: { 'Accept': 'application/json' } }
      );
      if (!respuesta.ok) {
        if (solicitudActual === solicitudSubcategorias) {
          subcategoriaSelect.replaceChildren(new Option('No se pudieron cargar', ''));
          subcategoriasFeedback.textContent = 'No se pudieron cargar las subcategorías.';
        }
        return;
      }
      const subcategorias = await respuesta.json();
      if (solicitudActual !== solicitudSubcategorias) return;

      subcategoriaSelect.replaceChildren(new Option('Todas', ''));
      subcategorias.forEach(subcategoria => {
        subcategoriaSelect.add(new Option(subcategoria.nombre, subcategoria.id));
      });
      subcategoriaSelect.disabled = false;
      subcategoriasFeedback.textContent = `${subcategorias.length} subcategorías disponibles.`;
    } catch (error) {
      if (solicitudActual !== solicitudSubcategorias) return;
      subcategoriaSelect.replaceChildren(new Option('No se pudieron cargar', ''));
      subcategoriasFeedback.textContent = 'No se pudieron cargar las subcategorías.';
    }
  });
