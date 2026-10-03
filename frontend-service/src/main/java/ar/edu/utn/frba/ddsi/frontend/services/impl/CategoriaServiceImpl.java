package ar.edu.utn.frba.ddsi.frontend.services.impl;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.services.CategoriaService;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class CategoriaServiceImpl implements CategoriaService {


  @Override
  public CategoriaResponse findById(Long idDonacion) {
    return null;
  }

  @Override
  public List<CategoriaResponse> findAll() {
    return null;
  }

}
