package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
public class RegistroEstadoDonacion {
  private EstadoDonacion estadoDonacion;
  private LocalDateTime fechaDeRegistro;
  private LocalDateTime fechaDeFinalizacion;
  private String motivo;
}
