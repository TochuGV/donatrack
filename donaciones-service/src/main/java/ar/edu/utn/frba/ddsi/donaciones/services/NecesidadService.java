package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;

import java.util.List;

public interface NecesidadService {
  List<NecesidadResponse> findAll();
  NecesidadResponse findById(Long id);
  NecesidadResponse create(NecesidadCreateRequest request);
  NecesidadResponse update(Long id, NecesidadUpdateRequest request);
  void delete(Long id);
  void evaluacionDiariaNecesidadesVencidas();
}