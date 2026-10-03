package ar.edu.utn.frba.ddsi.frontend.services.impl;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.services.NecesidadService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NecesidadServiceImpl implements NecesidadService {

  @Override
  public List<NecesidadResponse> findAll() {
    return List.of();
  }

  @Override
  public NecesidadResponse findById(Long id) {
    return null;
  }

  @Override
  public NecesidadResponse create(NecesidadCreateRequest request) {
    return null;
  }

  @Override
  public NecesidadResponse update(Long id, NecesidadUpdateRequest request) {
    return null;
  }

  @Override
  public void delete(Long id) {

  }

}
