package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;

import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import org.springframework.stereotype.Service;


@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaServiceImpl(CategoriaRepository repository) {
      this.repository = repository;
    }

    @Override
    public Categoria getCategoriaPorId(Long idCategoria){
      return  this.repository.findById(idCategoria).get();
    }

}
