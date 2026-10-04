package ar.edu.utn.frba.ddsi.frontend.donaciones.dto.donacion;

import java.time.LocalDate;

public record FiltrosDonacionDTO(
  Long idDonanteHumano,
  Long idDonanteJuridico,
  String estadoDonacion,
  Long idSubcategoria,
  Long idNecesidad,
  Long idEntidad,
  LocalDate desde,
  LocalDate hasta
) {}