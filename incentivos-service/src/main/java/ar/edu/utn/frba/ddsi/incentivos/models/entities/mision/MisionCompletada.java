package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class MisionCompletada {
  private Mision mision;
  private LocalDate fechaCompletada;
  private InsigniaObtenida insigniaObtenida;
}
