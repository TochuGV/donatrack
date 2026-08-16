package ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Imagen {
  private String descripcion;
  private String url;

  public Imagen(String descripcion) {
    this.descripcion = descripcion;
  }

  public Imagen(String descripcion, String url) {
    this.descripcion = descripcion;
    this.url = url;
  }
}
