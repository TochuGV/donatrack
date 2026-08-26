package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Importacion {
  private LocalDate fecha = LocalDate.now();
  private Integer exitos = 0;
  private Integer fallos = 0;
  private List<PersonaHumana> personasHumanas;
  private List<PersonaJuridica> personasJuridicas;

  public void registrarExito() { this.exitos++; }
  public void registrarFallo() { this.fallos++; }

}