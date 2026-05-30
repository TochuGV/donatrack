package ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public class Categoria {
  private String nombre;
  private List<Mision> misiones;
  private Categoria siguienteCategoria;

  public Mision obtenerPrimeraMision() {
    if (misiones != null && !misiones.isEmpty()) return misiones.getFirst();
    return null;
  }

  public Mision obtenerSiguienteMision(Mision misionActual) {
    int index = misiones.indexOf(misionActual);
    if (index != -1 && index + 1 < misiones.size()) return misiones.get(index + 1);
    return null;
  }

  public boolean tieneSiguiente() {
    return this.siguienteCategoria != null;
  }
}
