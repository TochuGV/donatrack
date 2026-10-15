package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.CategorizacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {
  private final CategoriaRepository categoriaRepository;
  private final CategorizacionMapper mapper;

  @Override
  public List<CategoriaResponse> getAll(){
    return this.categoriaRepository.findAll().stream().map(this.mapper::toCategoriaResponse).toList();
  }

  @Override
  public CategoriaResponse getById(Long id){
    return this.mapper.toCategoriaResponse(this.obtenerPorId(id));
  }

  private Categoria obtenerPorId(Long id){
    return this.categoriaRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna categoria con el ID: " + id));
  }
}
