package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

public record DonacionUpdateRequestDTO(
  Integer cantidadCorregida,
  String nuevaDescripcion
) {}
