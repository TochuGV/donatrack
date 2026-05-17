package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

public record DonacionRequest(
  String descripcion,
  //List<ItemBien> bienes,
  Long IdDonante
) {
}
