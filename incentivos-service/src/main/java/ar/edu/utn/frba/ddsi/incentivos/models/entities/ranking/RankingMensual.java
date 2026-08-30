package ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "RankingMensual")
public class RankingMensual {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha", nullable = false)
  private LocalDate fecha;

  @OneToMany(mappedBy = "rankingMensual", cascade = CascadeType.ALL)
  private List<PosicionRanking> posiciones = new ArrayList<>();

  public RankingMensual(LocalDate fecha, List<PosicionRanking> posiciones) {
    this.fecha = fecha;
    this.posiciones = posiciones != null ? new ArrayList<>(posiciones) : new ArrayList<>();
  }

  public void agregarPosicion(PosicionRanking posicion) {
    this.posiciones.add(posicion);
  }

  public RankingMensual (LocalDate fecha) {
    this.fecha = fecha;
  }

  public List<PosicionRanking> obtenerPosiciones() {
    return Collections.unmodifiableList(this.posiciones);
  }
}