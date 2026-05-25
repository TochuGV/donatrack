package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.List;
import java.util.Map;

public class AlgoritmoDeCompatibilidadSemantica implements Algoritmo{


  @Override
  public Ranking buscarCandidatos(DonacionSegmentada donacion, List<Necesidad> necesidades, Map<EntidadBeneficiaria, Integer> entregasTrimestrales){
    return null;
  }
}
