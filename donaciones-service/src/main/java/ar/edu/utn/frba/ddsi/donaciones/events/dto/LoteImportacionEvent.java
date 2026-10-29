package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import java.util.List;

public record LoteImportacionEvent(
  Long importacionId,
  int numeroLote,
  boolean esUltimoLote,
  List<FilaImportacionEvent> filas
) {}
