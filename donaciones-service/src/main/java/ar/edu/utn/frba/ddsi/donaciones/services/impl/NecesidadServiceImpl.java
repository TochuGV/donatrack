package ar.edu.utn.frba.ddsi.donaciones.services.impl;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.mappers.NecesidadesMapper;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadesMapper mapper;

  public NecesidadServiceImpl(NecesidadesMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public List<NecesidadResponseDTO> findAllNecesidades(EntidadBeneficiaria entidad) {
    return entidad.obtenerNecesidades().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public NecesidadResponseDTO findNecesidadById(long necesidadId, EntidadBeneficiaria entidadBeneficiaria) {
    return this.mapper.toResponse(entidadBeneficiaria.encontrarNecesidad(necesidadId));
  }

  // Como no puedo guardar la necesidad en una variable local hago un array tipo necesidad guardo la necesidad y la devuelvo
  @Override
  public NecesidadResponseDTO updateNecesidad(Long necesidadId, EntidadBeneficiaria entidadBeneficiaria, NecesidadUpdateRequest request) {
    Necesidad necesidad = entidadBeneficiaria.obtenerNecesidades()
            .stream()
            .filter(n -> n.getNecesidadId()==necesidadId)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Necesidad iD invalida"));
    necesidad.actualizarDatos(request);
    return this.mapper.toResponse(necesidad);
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
    entidadBeneficiaria.borrarNecesidad(necesidadId);

  }
}
