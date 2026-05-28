package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter

public class Categoria {
  private Long id;
  private String nombre;
  private TipoDeProducto tipoDeProducto;

  public Categoria(String nombre, TipoDeProducto tipoDeProducto) {
    this.nombre = nombre;
    this.tipoDeProducto = tipoDeProducto;
  }
}
