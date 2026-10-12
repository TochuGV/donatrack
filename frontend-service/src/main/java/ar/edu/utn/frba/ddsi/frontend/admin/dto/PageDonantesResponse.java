package ar.edu.utn.frba.ddsi.frontend.admin.dto;

import java.util.List;

public record PageDonantesResponse(
    List<DonanteBusquedaDTO> content,
    long totalElements,
    int totalPages,
    int number,
    int size
) {}
