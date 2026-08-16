package ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class CategoriaCompletada {
  private final Categoria categoria;
  private final LocalDate fecha;
}
