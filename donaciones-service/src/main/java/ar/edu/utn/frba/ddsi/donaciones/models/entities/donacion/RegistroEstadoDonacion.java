package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
public class RegistroEstadoDonacion {
  private EstadoDonacion estadoDonacion;
  private LocalDateTime fechaDeRegistro;
  private LocalDateTime fechaDeFinalizacion;
  private String motivo;
}
