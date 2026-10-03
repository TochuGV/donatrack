package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.CategorizacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;

import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository repository;
    private final CategorizacionMapper mapper;
    public CategoriaServiceImpl(CategoriaRepository repository, CategorizacionMapper mapper)
    {
      this.repository = repository;
      this.mapper = mapper;
    }

    @Override
    public CategoriaResponse getCategoriaPorId(Long idCategoria){
      return  this.mapper.toCategoriaResponse(this.obtenerPorId(idCategoria));
    }

  @Override
  public List<CategoriaResponse> getAll(){
    return  this.repository.findAll().stream().map(this.mapper::toCategoriaResponse).toList();
  }

    private Categoria obtenerPorId(Long idCategoria){
    return  this.repository.findById(idCategoria)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna categoria con el ID: " + idCategoria));
  }

}
