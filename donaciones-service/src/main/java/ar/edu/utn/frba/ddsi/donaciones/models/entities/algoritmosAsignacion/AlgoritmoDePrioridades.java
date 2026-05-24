package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;

import static java.util.stream.Collectors.toList;

public class AlgoritmoDePrioridades implements Algoritmo{

  @Override
  public List<Ranking> generarRankings (List<DonacionSegmentada> donacionesEnDeposito, List<Necesidad> necesidades) {
    return donacionesEnDeposito.stream().map(donacion -> this.buscarCandidatos(donacion, necesidades)).toList();
  }

  @Override
  public Ranking buscarCandidatos(DonacionSegmentada donacion, List<Necesidad> necesidades){

  }
}
