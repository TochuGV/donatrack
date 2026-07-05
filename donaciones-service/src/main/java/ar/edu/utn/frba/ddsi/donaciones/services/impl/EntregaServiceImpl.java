package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntregaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntregaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EntregaServiceImpl implements EntregaService {
  private final DonacionRepository donacionRepository;
  private final PersonaHumanaRepository  personaHumanaRepository;
  private final PersonaJuridicaRepository  personaJuridicaRepository;
  private final EntregaMapper mapper;
  public EntregaServiceImpl(DonacionRepository donacionRepository, PersonaHumanaRepository  personaHumanaRepository, PersonaJuridicaRepository  personaJuridicaRepository,  EntregaMapper mapper) {
    this.donacionRepository = donacionRepository;
    this.personaHumanaRepository = personaHumanaRepository;
    this.personaJuridicaRepository = personaJuridicaRepository;
    this.mapper = mapper;
  }

  @Override
  public List<EntregaResponse> obtenerEntregasDelDia(){

    FiltrosDonacion filtro = new FiltrosDonacion();
    filtro.setEstadoDonacion(EstadoDonacion.ASIGNACION_REALIZADA);
    List<DonacionSegmentada> donaciones = this.donacionRepository.getAllFiltered(filtro);
    return donaciones.stream().map(donacion -> this.mapper.toResponse(donacion, this.obtenerContactoDonante(donacion))).toList();
  }

  public MedioContacto obtenerContactoDonante(DonacionSegmentada donacion){
    if(donacion.getLoteDonacion().getDonanteHumano() != null){
      PersonaHumana donante = donacion.getLoteDonacion().getDonanteHumano();
      return donante.obtenerMedioContactoPreferido();
    }
    else{
      PersonaJuridica donante = donacion.getLoteDonacion().getDonanteJuridico();
      return donante.obtenerMediosContacto().getFirst();
    }
  }

}
