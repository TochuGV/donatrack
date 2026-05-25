package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DonacionResponse(
    Long idDonacion,
    String subcategoria,
    Integer cantidad,
    String unidadDeMedida,
    String estadoDonacion,
    //Long idNecesidad,
    LocalDateTime fechaRegistro
) {
}
