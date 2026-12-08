package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "Regla")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoRegla", discriminatorType = DiscriminatorType.STRING)
public abstract class Regla {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public abstract Integer procesar(Donacion donacion, Integer progresoActual);
}