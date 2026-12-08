package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.direccion;

public record DireccionDTO(
    String calle,
    Integer altura,
    String ciudad,
    String provincia,
    String pais
) {
}
