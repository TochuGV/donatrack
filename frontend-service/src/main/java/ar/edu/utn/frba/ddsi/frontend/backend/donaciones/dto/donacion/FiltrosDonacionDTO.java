package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion;

import java.time.LocalDate;

public record FiltrosDonacionDTO(
  Long idDonanteHumano,
  Long idDonanteJuridico,
  String estadoDonacion,
  Long idCategoria,
  Long idSubcategoria,
  Long idNecesidad,
  Long idEntidad,
  LocalDate desde,
  LocalDate hasta,
  String texto
) {
  public FiltrosDonacionDTO(
      Long idDonanteHumano,
      Long idDonanteJuridico,
      String estadoDonacion,
      Long idCategoria,
      Long idSubcategoria,
      Long idNecesidad,
      Long idEntidad,
      LocalDate desde,
      LocalDate hasta
  ) {
    this(idDonanteHumano, idDonanteJuridico, estadoDonacion, idCategoria, idSubcategoria, idNecesidad, idEntidad, desde, hasta, null);
  }

  public static FiltrosDonacionDTO soloEstado(String estadoDonacion) {
    return new FiltrosDonacionDTO(null, null, estadoDonacion, null, null, null, null, null, null, null);
  }
}