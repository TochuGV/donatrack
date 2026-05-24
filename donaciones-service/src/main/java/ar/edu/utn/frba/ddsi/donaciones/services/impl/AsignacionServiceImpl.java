package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Algoritmo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Ranking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AsignacionServiceImpl implements AsignacionService {
  private final DonacionRepository donacionRepository;
  private final NecesidadRepository necesidadRepository;
  private final List<Algoritmo> algoritmosAsignacion;
  public AsignacionServiceImpl(DonacionRepository donacionRepository, NecesidadRepository necesidadRepository, List<Algoritmo> algoritmosAsignacion){
    this.donacionRepository = donacionRepository;
    this.necesidadRepository = necesidadRepository;
    this.algoritmosAsignacion = algoritmosAsignacion;
  }

  @Override
  public List<Ranking> generarRankings() {
    FiltrosDonacion filtro = new FiltrosDonacion(null, EstadoDonacion.EN_DEPOSITO, null, null, null);
    List<DonacionSegmentada> donacionesEnDeposito = donacionRepository.getAllFiltered(filtro);
    //Devuelve todas las donaciones en Deposito;
    List<Necesidad> necesidadesPendientes = necesidadRepository.findAll();
    Map<EntidadBeneficiaria, List<Necesidad>> diccionarioEntidades = necesidadesPendientes.stream()
        .collect(Collectors.groupingBy(Necesidad::getEntidadBeneficiaria));
    return null;
  }

  private Integer contarDonacionesUltimoTrimestre(EntidadBeneficiaria entidad) {
    // TODO: Ver filtros o lo que sea necesario.
    return 0;
  }
}
