package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignaciónDonación;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Ranking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;

public interface AsignacionService {
  List<CandidatosAsignaciónDonación> generarRankings();
}
