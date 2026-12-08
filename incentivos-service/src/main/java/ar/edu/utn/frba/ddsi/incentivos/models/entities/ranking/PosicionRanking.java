package ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
    name = "posicion_ranking",
    indexes = @Index(name = "idx_posicion_ranking_paginacion", columnList = "ranking_mensual_id, posicion")
)
public class PosicionRanking {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "cantidadMisionesCompletadas")
  private Integer cantidadMisionesCompletadas;

  @Column(name = "posicion")
  private Integer posicion;

  @ManyToOne
  @JoinColumns({
          @JoinColumn(name = "donanteId", referencedColumnName = "id"),
          @JoinColumn(name = "tipoDonante", referencedColumnName = "tipoDonante")
  })
  private Donante donante;

  @ManyToOne
  @JoinColumn(name = "ranking_mensual_id", nullable = false)
  private RankingMensual rankingMensual;

  public PosicionRanking(Donante donante, Integer cantidadMisionesCompletadas, Integer posicion, RankingMensual rankingMensual) {
    this.donante = donante;
    this.cantidadMisionesCompletadas = cantidadMisionesCompletadas;
    this.posicion = posicion;
    this.rankingMensual = rankingMensual;
  }
}
