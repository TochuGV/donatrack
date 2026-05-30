package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

import java.util.HashSet;
import java.util.Set;

public class ReglaCompletitud implements Regla {
  private final Set<String> categoriasDonadas = new HashSet<>();

  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    if (donacion.getCategoria() != null && !categoriasDonadas.contains(donacion.getCategoria())) {
      categoriasDonadas.add(donacion.getCategoria());
      return progresoActual + 1;
    }
    return progresoActual;
  }
}