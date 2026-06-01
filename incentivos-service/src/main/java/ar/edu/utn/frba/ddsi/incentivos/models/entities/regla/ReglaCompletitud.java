package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

import java.util.HashSet;
import java.util.Set;

public class ReglaCompletitud implements Regla {
  private final Set<String> categoriasDonadas = new HashSet<>();

  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    if (donacion.getSubCategoria() != null && !categoriasDonadas.contains(donacion.getSubCategoria())) {
      categoriasDonadas.add(donacion.getSubCategoria());
      return progresoActual + 1;
    }
    return progresoActual;
  }
}