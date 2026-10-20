package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

import java.util.List;

public record PageDonantesResponse(
    List<DonanteBusquedaDTO> content,
    long totalElements,
    int totalPages,
    int number,
    int size
) {}
