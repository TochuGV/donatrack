package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;

import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class Ranking {
  private DonacionSegmentada donacion;
  private List<PuntuacionNecesidad> candidatos;
}
