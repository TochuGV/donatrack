package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;

import java.time.LocalDate;
import java.util.List;

public record DonacionResponse(
    Long idDonacion,
    List<ItemBien> bienes,
    Subcategoria subCategoria,
    EstadoDonacion estadoDonacion,
    Long idDonante,
    LocalDate fechaRegistro
) {
}
