package ar.edu.utn.frba.ddsi.logistica.dto.camion;

import ar.edu.utn.frba.ddsi.logistica.dto.medida.MedidaDTO;

public record CamionResponse(
    Long Id,
    String patente,
    MedidaDTO capacidadEnVolumen,
    MedidaDTO altura,
    MedidaDTO capacidadDeCarga,
    ChoferDTO chofer,
    boolean disponible
) {}
