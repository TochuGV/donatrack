package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadUpdateRequest;
import java.util.List;

public interface NecesidadService {
  List<NecesidadResponse> findAll();
  NecesidadResponse findById(Long id);
  NecesidadResponse create(NecesidadCreateRequest request);
  NecesidadResponse update(Long id, NecesidadUpdateRequest request);
  void delete(Long id);
}