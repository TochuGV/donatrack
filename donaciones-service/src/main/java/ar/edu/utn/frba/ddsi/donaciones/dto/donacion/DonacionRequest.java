package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;

import java.util.List;

public record DonacionRequest(
  String descripcion,
  //List<ItemBien> bienes,
  Long IdDonante
) {
}
