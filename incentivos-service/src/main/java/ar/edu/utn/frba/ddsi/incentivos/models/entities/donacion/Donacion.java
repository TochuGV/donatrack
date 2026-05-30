package ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class Donacion {
  private Long id;
  private LocalDate fecha;
  private Integer cantidadBienes;
  private String categoria;
  private boolean exitosa;
}