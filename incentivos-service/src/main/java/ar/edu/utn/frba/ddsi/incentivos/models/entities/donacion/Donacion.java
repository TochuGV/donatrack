package ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class Donacion {
  private LocalDate fecha;
  private Integer cantidadBienes;
  private String categoria;
  private boolean exitosa;
}