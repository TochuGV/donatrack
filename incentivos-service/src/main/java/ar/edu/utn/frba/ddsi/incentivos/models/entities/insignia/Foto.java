package ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Foto {
  private String descripcion;
  private String url;

  public Foto(String descripcion) {
    this.descripcion = descripcion;
  }
}
