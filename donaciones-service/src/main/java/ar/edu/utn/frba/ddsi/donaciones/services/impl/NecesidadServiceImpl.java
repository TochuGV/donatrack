package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdatePeriodoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.NecesidadExtraordinariaEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.NecesidadRecurrenteEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoNecesidadEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.mapper.NecesidadesMapper;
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
  public NecesidadResponseDTO createNecesidad(NecesidadExtraordinariaCreateRequest request, EntidadBeneficiaria entidadBeneficiaria) {
    TipoNecesidadEstrategia necesidadExtraordinaria = new NecesidadExtraordinariaEstrategia(request.evento());
    Necesidad necesidad = new Necesidad(0L,request.bienes().getFirst().obtenerSubcategoria(), request.descripcion(), necesidadExtraordinaria ,request.bienes());
    entidadBeneficiaria.agregarNecesidad(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public NecesidadResponseDTO createNecesidad(NecesidadRecurrenteCreateRequest request, EntidadBeneficiaria entidadBeneficiaria) {
    TipoNecesidadEstrategia necesidadRecurrente = new NecesidadRecurrenteEstrategia(request.periodo());
    Necesidad necesidad = new Necesidad(0L,request.bienes().getFirst().obtenerSubcategoria(), request.descripcion(),necesidadRecurrente ,request.bienes());
    entidadBeneficiaria.agregarNecesidad(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public NecesidadResponseDTO  findNecesidadById(long necesidadId, EntidadBeneficiaria entidadBeneficiaria) {
    return this.mapper.toResponse(entidadBeneficiaria.findNecesidadById(necesidadId));
  }

  @Override
  public NecesidadResponseDTO updateNecesidadExtraordinaria(long necesidadId, NecesidadExtraordinariaRequest request) {
    return null;
  }


  @Override
  public NecesidadResponseDTO updateNecesidadRecurrente(long necesidadId, EntidadBeneficiaria entidadBeneficiaria, NecesidadUpdatePeriodoRequest request) {
    return null;
  }

  @Override
  public void deleteNecesidadById(long necesidadId,EntidadBeneficiaria entidadBeneficiaria{
    entidadBeneficiaria.deleteNecesidadById(necesidadId);

  }

}
