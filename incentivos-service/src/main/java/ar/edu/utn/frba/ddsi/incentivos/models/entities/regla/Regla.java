package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

public interface Regla {
  Integer procesar(Donacion donacion, Integer progresoActual);
}