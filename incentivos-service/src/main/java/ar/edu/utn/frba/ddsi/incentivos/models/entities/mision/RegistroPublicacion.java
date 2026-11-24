package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "RegistroPublicacion")
public class RegistroPublicacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "redSocial", columnDefinition = "VARCHAR(50)", nullable = false)
  private String redSocial;

  @Column(name = "contenido", columnDefinition = "TEXT", nullable = false)
  private String contenido;

  @Column(name = "descripcion", columnDefinition = "TEXT")
  private String descripcion;

  @Column(name = "fechaPublicacion", nullable = false)
  private LocalDateTime fechaPublicacion;

  public RegistroPublicacion(String redSocial, String contenido, String descripcion, LocalDateTime fechaPublicacion) {
    this.redSocial = redSocial;
    this.contenido = contenido;
    this.descripcion = descripcion;
    this.fechaPublicacion = fechaPublicacion != null ? fechaPublicacion : LocalDateTime.now();
  }
}
