package ar.edu.utn.frba.ddsi.donaciones.dto.donantes;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.EstadoImportacion;
import java.time.LocalDate;

public record ImportacionResponse(
  Long id,
  LocalDate fecha,
  EstadoImportacion estado,
  Integer exitos,
  Integer fallos,
  Integer porcentaje
) {}
