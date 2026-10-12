package ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking;

import ar.edu.utn.frba.ddsi.incentivos.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
    name = "ranking_mensual",
    uniqueConstraints = @UniqueConstraint(name = "uq_ranking_fecha", columnNames = {"fecha"}),
    indexes = @Index(name = "idx_ranking_mensual_fecha", columnList = "fecha")
)
public class RankingMensual {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha", nullable = false)
  private LocalDate fecha;

  @Column(name = "total_donantes_activos")
  private Integer totalDonantesActivos;

  @Column(name = "total_misiones_completadas")
  private Integer totalMisionesCompletadas;

  @OneToMany(mappedBy = "rankingMensual", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<PosicionRanking> posiciones = new ArrayList<>();

  public RankingMensual(LocalDate fecha, List<PosicionRanking> posiciones) {
    this.fecha = fecha;
    this.posiciones = posiciones != null ? new ArrayList<>(posiciones) : new ArrayList<>();
  }

  public RankingMensual(LocalDate fecha, Integer totalDonantesActivos, Integer totalMisionesCompletadas) {
    this.fecha = fecha;
    this.totalDonantesActivos = totalDonantesActivos;
    this.totalMisionesCompletadas = totalMisionesCompletadas;
  }

  public RankingMensual(LocalDate fecha) {
    this.fecha = fecha;
  }

  public void agregarPosicion(PosicionRanking posicion) {
    this.posiciones.add(posicion);
  }

  public void limpiarPosiciones() {
    this.posiciones.clear();
  }

  public void actualizarTotales(Integer totalDonantesActivos, Integer totalMisionesCompletadas) {
    this.totalDonantesActivos = totalDonantesActivos;
    this.totalMisionesCompletadas = totalMisionesCompletadas;
  }

  public List<PosicionRanking> obtenerPosiciones() {
    return Collections.unmodifiableList(this.posiciones);
  }

  public PosicionRanking obtenerPosicionPorId(Long id, TipoDonante tipoDonante) {
    return this.posiciones.stream().filter(p -> p.getId().equals(id) && tipoDonante.equals(p.getDonante().getTipoDonante())).findFirst().
        orElseThrow(() -> new ResourceNotFoundException("El Donante no se encuentra en el Ranking"));
  }

  public Integer cantidadDonantesActivos() {
    return this.totalDonantesActivos != null ? this.totalDonantesActivos : this.posiciones.size();
  }

  public Integer cantidadMisionesCompletadas() {
    return this.totalMisionesCompletadas != null ? this.totalMisionesCompletadas :
        this.posiciones.stream().map(PosicionRanking::getCantidadMisionesCompletadas).reduce(0, Integer::sum);
  }
}