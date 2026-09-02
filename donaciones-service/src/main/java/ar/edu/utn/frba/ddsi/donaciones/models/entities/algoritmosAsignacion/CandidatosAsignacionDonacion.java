package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Entity
@Table(name = "CandidatosAsignacionDonacion")
public class CandidatosAsignacionDonacion {
  @Setter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Setter
  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "donacionSegmentadaId")
  private DonacionSegmentada donacion;

  @Column(name = "fechaEjecucion", columnDefinition = "DATE", nullable = false)
  private LocalDateTime fechaEjecucion;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "candidatosAsignacionDonacionId", referencedColumnName = "id")
  private List<Ranking> rankings;

  public CandidatosAsignacionDonacion (DonacionSegmentada donacion, List<Ranking> rankings) {
    this.donacion = donacion;
    this.fechaEjecucion = LocalDateTime.now();
    this.rankings = rankings;
  }
}
