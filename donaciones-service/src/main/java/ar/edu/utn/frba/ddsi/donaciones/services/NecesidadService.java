package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;

import java.util.List;

public interface NecesidadService {
  List<NecesidadResponseDTO> findAll();

  NecesidadResponseDTO findById(Long id);

  NecesidadResponseDTO create(NecesidadCreateRequestDTO request);

  NecesidadResponseDTO update(Long id, NecesidadUpdateRequestDTO request);

  void delete(Long id);

  void evaluacionDiariaNecesidadesVencidas();
}