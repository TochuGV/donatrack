package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntregaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntregaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EntregaServiceImpl implements EntregaService {
  private final DonacionRepository donacionRepository;
  private final EntregaMapper mapper;
  public EntregaServiceImpl(DonacionRepository donacionRepository,  EntregaMapper mapper) {
    this.donacionRepository = donacionRepository;
    this.mapper = mapper;
  }

  @Override
  public List<EntregaResponse> obtenerEntregasDelDia(){
    FiltrosDonacion filtro = new FiltrosDonacion();
    filtro.setEstadoDonacion(EstadoDonacion.ASIGNACION_REALIZADA);
    List<DonacionSegmentada> donaciones = this.donacionRepository.getAllFiltered(filtro);
    return donaciones.stream().map(this.mapper::toResponse).toList();
  }

}
