package ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Imagen {
  @Column(name = "descripcionImagen", columnDefinition = "TEXT")
  private String descripcion;
  @Column(name = "urlImagen", columnDefinition = "TEXT")
  private String url;
}
