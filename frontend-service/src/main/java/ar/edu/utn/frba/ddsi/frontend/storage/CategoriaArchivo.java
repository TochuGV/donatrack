package ar.edu.utn.frba.ddsi.frontend.storage;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CategoriaArchivo {
  BIENES("bienes"),
  ENTREGAS("entregas"),
  ENTIDADES("entidades"),
  INSIGNIAS("insignias");

  private final String directorio;
}
