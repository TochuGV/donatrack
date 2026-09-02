package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
import java.util.Objects;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@Getter
@Setter
@Entity
@Table(name = "Ranking")
public class Ranking {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "origen", columnDefinition = "VARCHAR(25)", nullable = false)
  private String origen;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "rankingId", referencedColumnName = "id")
  private List<PuntuacionNecesidad> candidatos;

  public Ranking(
      String origen,
      List<PuntuacionNecesidad> candidatos
  ) {
    this.origen = origen;
    this.candidatos = candidatos;
  }

  public String origen() {
    return origen;
  }

  public List<PuntuacionNecesidad> candidatos() {
    return candidatos;
  }
}
