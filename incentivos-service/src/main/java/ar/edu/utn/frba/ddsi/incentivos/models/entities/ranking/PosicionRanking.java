package ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class PosicionRanking {
  private Long idDonante;
  private Integer cantidadMisionesCompletadas;
  private Integer posicion;
}
