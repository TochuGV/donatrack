package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion;

import jakarta.validation.constraints.NotNull;

public record CamionUpdateRequest(
    @NotNull(message = "Se debe especificar un chofer")
    ChoferDTO chofer,
    Boolean estaDisponible //Esto se sigue usando ???
) {}
