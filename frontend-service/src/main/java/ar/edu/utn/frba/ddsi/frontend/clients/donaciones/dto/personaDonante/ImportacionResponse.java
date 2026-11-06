package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante;

import java.time.LocalDate;

public record ImportacionResponse(
  Long id,
  LocalDate fecha,
  String estado,
  Integer exitos,
  Integer fallos,
  Integer porcentaje
) {}
