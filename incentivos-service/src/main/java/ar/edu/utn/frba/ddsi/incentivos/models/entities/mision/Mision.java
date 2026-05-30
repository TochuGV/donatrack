package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.regla.Regla;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Mision {
  private TipoMision tipo;
  private Integer cantidadObjetivo;
  private Regla regla;
  private Insignia insignia;
}
