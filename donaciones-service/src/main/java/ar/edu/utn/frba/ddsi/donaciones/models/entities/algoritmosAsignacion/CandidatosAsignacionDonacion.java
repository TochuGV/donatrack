package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor

public class CandidatosAsignacionDonacion {
  @Setter @Getter
  private Long id;
  @Setter @Getter
  private DonacionSegmentada donacion;
  private LocalDateTime fechaEjecucion;
  private List<Ranking> rankings;

  public CandidatosAsignacionDonacion (DonacionSegmentada donacion, List<Ranking> rankings) {
    this.donacion = donacion;
    this.fechaEjecucion = LocalDateTime.now();
    this.rankings = rankings;
  }
}
