package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class Categoria {
  private String nombre;
  private TipoDeProducto tipoDeProducto;
  private Long idCategoria;
}
