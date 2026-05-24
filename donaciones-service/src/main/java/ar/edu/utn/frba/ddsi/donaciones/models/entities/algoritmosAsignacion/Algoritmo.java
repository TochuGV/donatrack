package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;
//Se le tendria que pasar las donaciones en deposito, y  las necesidades disponibles desde un service externo
public interface Algoritmo {
  List<Ranking> generarRankings(List<DonacionSegmentada> donacionesEnDeposito, List<Necesidad> necesidades);
  Ranking buscarCandidatos(DonacionSegmentada donacion, List<Necesidad> necesidades);
}
