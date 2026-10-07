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
  LocalDate hasta
) {}