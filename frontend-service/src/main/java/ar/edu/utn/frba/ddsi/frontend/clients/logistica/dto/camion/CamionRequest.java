package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion;

import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.medida.MedidaDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CamionRequest(
    @NotBlank(message = "Se debe especificar una patente")
    String patente,
    @NotNull(message = "Se debe especificar una capacidad de volumen")
    MedidaDTO capacidadEnVolumen,
    @NotNull(message = "Se debe especificar una altura")
    MedidaDTO altura,
    @NotNull(message = "Se debe especificar capacidad de carga")
    MedidaDTO capacidadDeCarga,
    @NotNull(message = "Se debe especificar un chofer")
    ChoferDTO chofer
) {}
