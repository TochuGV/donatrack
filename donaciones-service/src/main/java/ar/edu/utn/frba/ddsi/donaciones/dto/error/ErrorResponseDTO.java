package ar.edu.utn.frba.ddsi.donaciones.dto.error;

import java.time.Instant;

public record ErrorResponseDTO (
      String error,
      String message,
      Instant timestamp
){}