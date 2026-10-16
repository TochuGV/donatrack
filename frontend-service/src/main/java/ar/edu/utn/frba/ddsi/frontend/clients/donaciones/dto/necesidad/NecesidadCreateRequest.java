package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.necesidad;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NecesidadCreateRequest(
    @NotNull(message = "Se debe especificar el id de la entidad")
    Long entidadId,
    @NotNull(message = "Se debe especificar el id de la subcategoria")
    Long subcategoriaId,
    @NotNull(message = "Se debe especificar una cantidad objetivo")
    @Min(value = 1, message = "La cantidad objetivo mínima debe ser 1")
    Integer cantidadObjetivo,
    @NotBlank(message = "Se debe especificar una descripcion")
    String descripcion,
    @NotBlank(message = "Se debe especificar el periodo")
    String periodo
) {
}