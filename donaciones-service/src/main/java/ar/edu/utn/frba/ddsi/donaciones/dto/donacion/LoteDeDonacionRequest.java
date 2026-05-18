package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.util.List;

public record LoteDeDonacionRequest(
  String descripcion,
  Long idDonanteHumano,
  Long idDonanteJuridico,
  List<ItemBienDTO> bienes
) {}
