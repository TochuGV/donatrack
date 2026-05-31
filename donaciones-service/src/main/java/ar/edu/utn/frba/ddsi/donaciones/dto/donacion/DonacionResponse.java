package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;


import java.time.LocalDateTime;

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
