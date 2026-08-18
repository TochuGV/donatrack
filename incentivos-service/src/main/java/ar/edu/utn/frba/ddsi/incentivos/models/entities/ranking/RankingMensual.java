package ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking;

import lombok.Getter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RankingMensual {
  @Getter
  private LocalDate fecha;
  private List<PosicionRanking> posiciones;

  public RankingMensual() { // Nose si se va a usar, pero por las dudas viste
    this.fecha = LocalDate.now();
    this.posiciones = new ArrayList<>();
  }

  public RankingMensual(LocalDate fecha, List<PosicionRanking> posiciones) {
    this.fecha = fecha;
    this.posiciones = posiciones != null ? new ArrayList<>(posiciones) : new ArrayList<>();
  }

  public List<PosicionRanking> obtenerPosiciones() {
    return Collections.unmodifiableList(this.posiciones);
  }
}