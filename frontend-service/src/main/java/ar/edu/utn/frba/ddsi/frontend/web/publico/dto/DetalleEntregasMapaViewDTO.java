package ar.edu.utn.frba.ddsi.frontend.web.publico.dto;

import java.util.List;

public record DetalleEntregasMapaViewDTO(
    boolean hayMas,
    List<EntregaMapaItemViewDTO> entregas
) {
}
