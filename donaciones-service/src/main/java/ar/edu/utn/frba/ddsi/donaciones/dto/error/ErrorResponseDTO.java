package ar.edu.utn.frba.ddsi.donaciones.dto.error;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO (
      String error,
      String message,
      Map<String, List<String>> details,
      Instant timestamp
){}