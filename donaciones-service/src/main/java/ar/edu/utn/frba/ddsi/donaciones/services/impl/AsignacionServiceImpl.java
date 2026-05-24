package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Ranking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AsignacionServiceImpl implements AsignacionService {
  private final DonacionRepository donacionRepository;
  private final NecesidadRepository necesidadRepository;

  public AsignacionServiceImpl(DonacionRepository donacionRepository, NecesidadRepository necesidadRepository){
    this.donacionRepository = donacionRepository;
    this.necesidadRepository = necesidadRepository;
  }

  public List<Ranking> generarRankings(List<DonacionSegmentada> donacionesEnDeposito, List<Necesidad> necesidades) {
      return null;
  }

  private Integer contarDonacionesUltimoTrimestre(EntidadBeneficiaria entidad) {
    return 0;
  }
}
