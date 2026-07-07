package ar.edu.utn.frba.ddsi.notificaciones.events.dto.incentivos;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.MedioContactoEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoriaCambiadaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String nombreNuevaCategoria
) {}