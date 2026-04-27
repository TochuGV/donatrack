package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.mapper.NecesidadesMapper;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadesMapper mapper;

  public NecesidadServiceImpl() {
    this.mapper = new NecesidadesMapper();
  }

  @Override
  public List<NecesidadResponseDTO> findAll(EntidadBeneficiaria entidadId) {
    return entidadId.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public NecesidadResponseDTO findNecesidadById(long necesidadId, EntidadBeneficiaria entidadBeneficiaria) {
    return this.mapper.toResponse(entidadBeneficiaria.findNecesidadById(necesidadId));
  }

  // Como no puedo guardar la necesidad en una variable local hago un array tipo necesidad guardo la necesidad y la devuelvo
  @Override
  public NecesidadResponseDTO updateNecesidad(Long necesidadId, EntidadBeneficiaria entidadBeneficiaria, NecesidadUpdateRequest request) {
    final Necesidad[] necesidad = new Necesidad[1];
    entidadBeneficiaria.findAll().forEach(n -> {
      if (n.getNecesidadId() == necesidadId) {
        n.actualizarDatos(request);
        necesidad[0] = n;
      }
    });
    return this.mapper.toResponse(necesidad[0]);
  }

  @Override
  public NecesidadResponseDTO createNecesidad(NecesidadExtraordinariaCreateRequest request, EntidadBeneficiaria entidadBeneficiaria) {
    Necesidad necesidad = this.mapper.toEntityExtraordinaria(request);
    entidadBeneficiaria.agregarNecesidad(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public NecesidadResponseDTO createNecesidad(NecesidadRecurrenteCreateRequest request, EntidadBeneficiaria entidadBeneficiaria) {
    Necesidad necesidad = this.mapper.toEntityRecurrente(request);
    entidadBeneficiaria.agregarNecesidad(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public void deleteNecesidadById(long necesidadId, EntidadBeneficiaria entidadBeneficiaria) {
    entidadBeneficiaria.deleteNecesidadById(necesidadId);

  }

}
