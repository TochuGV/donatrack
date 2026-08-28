package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

public abstract class Regla {
  public abstract Integer procesar(Donacion donacion, Integer progresoActual);
}