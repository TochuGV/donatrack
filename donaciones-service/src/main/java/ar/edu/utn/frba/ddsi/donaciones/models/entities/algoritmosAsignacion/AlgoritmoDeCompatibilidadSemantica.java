package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;

public class AlgoritmoDeCompatibilidadSemantica implements Algoritmo{

  @Override
  public List<Ranking> generarRankings (List<DonacionSegmentada> donacionesEnDeposito, List<Necesidad> necesidades) {
    return null;
  }

  @Override
  public Ranking buscarCandidatosParaDonacion(DonacionSegmentada donacion, List<Necesidad> necesidades){
    return null;
  }
}
