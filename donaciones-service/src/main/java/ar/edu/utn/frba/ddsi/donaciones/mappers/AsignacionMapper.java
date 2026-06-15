package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.PuntajeNecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.RankingDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.PuntuacionNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Ranking;
import org.springframework.stereotype.Component;

@Component
public class AsignacionMapper {
  public CandidatosAsignacionResponse toResponse(CandidatosAsignacionDonacion candidatosAsignacion) {
    return new CandidatosAsignacionResponse(
        candidatosAsignacion.getId(),
        candidatosAsignacion.getDonacion().getIdDonacion(),
        candidatosAsignacion.getRankings()
            .stream()
            .map(this::rankingToDTO)
            .toList(),
        candidatosAsignacion.getFechaEjecucion(),
        candidatosAsignacion.getDonacion().getLoteDonacion().getDescripcion()
    );
  }

  private RankingDTO rankingToDTO(Ranking ranking) {
    return new RankingDTO(
        ranking.candidatos()
            .stream()
            .map(this::puntuacionToDTO)
            .toList(),
        ranking.origen()
    );
  }

  public PuntajeNecesidadDTO puntuacionToDTO(PuntuacionNecesidad puntuacion) {
    return new PuntajeNecesidadDTO(
        puntuacion.necesidad().getId(),
        puntuacion.necesidad().getEntidadBeneficiaria().getRazonSocial(),
        puntuacion.puntaje(),
        puntuacion.puesto()
    );
  }
}
