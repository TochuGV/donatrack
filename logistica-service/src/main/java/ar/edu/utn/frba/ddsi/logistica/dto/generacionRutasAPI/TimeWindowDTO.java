package ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI;

import java.time.LocalDateTime;

public record TimeWindowDTO(
    LocalDateTime start,
    LocalDateTime end
) {}
