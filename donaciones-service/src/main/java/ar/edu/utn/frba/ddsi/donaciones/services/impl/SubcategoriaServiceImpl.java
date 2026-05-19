package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import org.springframework.stereotype.Service;


@Service
public class SubcategoriaServiceImpl implements SubcategoriaService {
  private final SubcategoriaRepository repository;

  public SubcategoriaServiceImpl(SubcategoriaRepository repository) {
    this.repository = repository;
  }

  @Override
  public Subcategoria getSubcategoriaPorId(Long idSubcategoria){
    return this.repository.findById(idSubcategoria)
            .orElseThrow(IllegalArgumentException::new);
  }
}
