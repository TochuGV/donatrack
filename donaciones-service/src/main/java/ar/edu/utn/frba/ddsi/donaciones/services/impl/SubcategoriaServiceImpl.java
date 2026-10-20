package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.CategorizacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubcategoriaServiceImpl implements SubcategoriaService {
  private final SubcategoriaRepository repository;
  private final CategorizacionMapper mapper;

  @Override
  public SubcategoriaResponse getSubcategoriaPorId(Long idSubcategoria){
    return this.mapper.toSubcategoriaResponse(this.obtenerPorId(idSubcategoria));
  }

  @Override
  public List<SubcategoriaResponse> getAllByCategoriaId(Long categoriaId){
    return this.repository.findByCategoria_Id(categoriaId).stream().map(this.mapper::toSubcategoriaResponse).toList();
  }

  @Override
  public List<SubcategoriaResponse> getAll() {
    return this.repository.findAll().stream().map(this.mapper::toSubcategoriaResponse).toList();
  }

  private Subcategoria obtenerPorId(Long id){
    return this.repository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna subcategoria con el ID: " + id));
  }
}
