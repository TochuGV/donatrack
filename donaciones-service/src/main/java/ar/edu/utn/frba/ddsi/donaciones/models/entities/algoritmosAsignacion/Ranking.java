package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;

import java.util.List;

public record Ranking (
  String origen,
  List<PuntuacionNecesidad> candidatos
) {}
