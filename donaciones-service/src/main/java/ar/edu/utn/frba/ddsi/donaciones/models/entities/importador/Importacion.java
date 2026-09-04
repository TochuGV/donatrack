package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor
@Getter
public class Importacion {
  private final LocalDate fecha = LocalDate.now();
  private Integer exitos = 0;
  private Integer fallos = 0;
  private List<PersonaHumana> personasHumanas = new ArrayList<>();
  private List<PersonaJuridica> personasJuridicas = new ArrayList<>();

  public void registrarExito() { this.exitos++; }
  public void registrarFallo() { this.fallos++; }

  public void agregarHumana(PersonaHumana humana) {
    this.personasHumanas.add(humana);
  }

  public void agregarJuridica(PersonaJuridica juridica) {
    this.personasJuridicas.add(juridica);
  }

  public List<PersonaHumana> obtenerHumanos() {
    return Collections.unmodifiableList(this.personasHumanas);
  }

  public List<PersonaJuridica> obtenerJuridicas() {
    return Collections.unmodifiableList(this.personasJuridicas);
  }

}