package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Ranking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;

import java.util.List;

public record CandidatosAsignaciónDonación (
    Long idDonacion,
    List<Ranking> ranking
){}
