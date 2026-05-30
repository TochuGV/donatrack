package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Getter;

public record PuntuacionNecesidad (
  Necesidad necesidad,
  Double puntaje
){}
