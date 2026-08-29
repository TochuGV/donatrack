package ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Donacion {
  private Long id;
  private LocalDateTime fecha;
  private Integer cantidadBienes;
  private String categoria;
  private String subCategoria;
  private boolean exitosa;
}