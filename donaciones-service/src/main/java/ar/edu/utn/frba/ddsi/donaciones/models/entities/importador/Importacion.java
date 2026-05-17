package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import java.time.LocalDate;

public class Importacion {
  private LocalDate fecha;
  private Integer exitos;
  private Integer fallos;

  public void registrarExito() {}
  public void registrarFallo() {}
}
