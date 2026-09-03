package ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "Insignia")
public class Insignia {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;
  @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
  private String descripcion;

  public Insignia (String nombre, String descripcion) {
    this.nombre = nombre;
    this.descripcion = descripcion;
  }
}
