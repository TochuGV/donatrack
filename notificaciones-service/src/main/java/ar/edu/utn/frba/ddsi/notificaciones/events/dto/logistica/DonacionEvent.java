package ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionEvent(
  Long id
  // El nombre, a lo mejor.
  // Podría realizar una petición para obtener las donaciones relacionadas?
) {}
