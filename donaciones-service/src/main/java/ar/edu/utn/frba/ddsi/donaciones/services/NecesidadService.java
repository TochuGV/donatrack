package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NecesidadService {
  Page<NecesidadResponse> findAll(Pageable pageable);
  NecesidadResponse findById(Long id);
  NecesidadResponse create(NecesidadCreateRequest request);
  NecesidadResponse update(Long id, NecesidadUpdateRequest request);
  void delete(Long id);
  void evaluacionDiariaNecesidadesVencidas();
}