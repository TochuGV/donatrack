package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Importador {
  private final List<Importacion> historialImportaciones = new ArrayList<>();

  public Importacion importarDesdeRuta(String ruta){}
  public List<Importacion> obtenerHistorialPorPeriodo(LocalDate inicio, LocalDate fin){}
}
