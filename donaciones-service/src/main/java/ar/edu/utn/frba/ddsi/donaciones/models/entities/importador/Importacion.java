package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor(access  = AccessLevel.PUBLIC)
@Getter
@Entity
@Table(name = "Importacion")
public class Importacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha", columnDefinition = "DATE", nullable = false)
  private final LocalDate fecha = LocalDate.now();

  @Column(name = "exitos", columnDefinition = "INTEGER", nullable = false)
  private Integer exitos = 0;

  @Column(name = "fallos", columnDefinition = "INTEGER", nullable = false)
  private Integer fallos = 0;

  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  @JoinColumn(name="importacionId")
  private List<PersonaHumana> personasHumanas = new ArrayList<>();

  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  @JoinColumn(name="importacionId")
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