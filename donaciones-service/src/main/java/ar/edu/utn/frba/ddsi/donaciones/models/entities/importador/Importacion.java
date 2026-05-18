package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Importacion {
  private LocalDate fecha = LocalDate.now();
  private Integer exitos = 0;
  private Integer fallos = 0;

  public void registrarExito() { this.exitos++; }
  public void registrarFallo() { this.fallos++; }

}