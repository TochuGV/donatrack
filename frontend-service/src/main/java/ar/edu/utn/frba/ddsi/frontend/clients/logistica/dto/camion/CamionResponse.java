package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion;


import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.medida.MedidaDTO;

public record CamionResponse(
    String id,
    String patente,
    MedidaDTO capacidadEnVolumen,
    MedidaDTO altura,
    MedidaDTO capacidadDeCarga,
    ChoferDTO chofer,
    boolean disponible
) {}
