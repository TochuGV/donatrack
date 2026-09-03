package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import jakarta.persistence.*;
import lombok.*;
import java.util.Objects;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@Getter
@Setter
@Entity
@Table(name = "PuntuacionNecesidad")
public class PuntuacionNecesidad {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "necesidadId")
  private Necesidad necesidad;

  @Column(name = "puntaje", columnDefinition = "FLOAT", nullable = false)
  private Double puntaje = 0d;

  public PuntuacionNecesidad(
      Necesidad necesidad,
      Double puntaje
  ) {
    this.necesidad = necesidad;
    this.puntaje = puntaje;
  }

  public Necesidad necesidad() {
    return necesidad;
  }

  public Double puntaje() {
    return puntaje;
  }
  
}
