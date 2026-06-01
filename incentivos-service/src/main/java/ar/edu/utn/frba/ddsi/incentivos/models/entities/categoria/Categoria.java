package ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@AllArgsConstructor
@Getter
public class Categoria {
  @Setter
  private String nombre;
  @Setter
  private Categoria siguienteCategoria;

  @Getter(AccessLevel.NONE)
  private List<Mision> misiones = new ArrayList<>();

  public Mision obtenerPrimeraMision() {
    if (misiones != null && !misiones.isEmpty()) return misiones.getFirst();
    return null;
  }

  public Mision obtenerSiguienteMision(Mision misionActual) {
    int index = misiones.indexOf(misionActual);
    if (index != -1 && index + 1 < misiones.size()) return misiones.get(index + 1);
    return null;
  }

  public List<Mision> obtenerMisiones() {
    return Collections.unmodifiableList(this.misiones);
  }

  public boolean tieneSiguiente() {
    return this.siguienteCategoria != null;
  }
}
