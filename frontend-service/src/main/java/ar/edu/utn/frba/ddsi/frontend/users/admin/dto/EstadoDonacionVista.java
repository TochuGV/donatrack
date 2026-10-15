package ar.edu.utn.frba.ddsi.frontend.users.admin.dto;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum EstadoDonacionVista {
  EN_DEPOSITO("En Depósito", "badge-info", true, true),
  ASIGNACION_REALIZADA("Asignación Realizada", "badge-info", true, false),
  LISTA_PARA_ENTREGAR("Lista para Entregar", "badge-success", true, true),
  EN_TRASLADO("En Traslado", "badge-warning", true, true),
  ENTREGADA("Entregada", "badge-success", false, true),
  ENTREGA_FALLIDA("Entrega Fallida", "badge-danger", true, true),
  VENCIDA("Vencida", "badge-danger", false, true);

  private final String label;
  private final String badgeClass;
  private final boolean editable;
  private final boolean seleccionableManual;

  EstadoDonacionVista(String label, String badgeClass, boolean editable, boolean seleccionableManual) {
    this.label = label;
    this.badgeClass = badgeClass;
    this.editable = editable;
    this.seleccionableManual = seleccionableManual;
  }

  public static EstadoDonacionVista desdeString(String estadoRaw) {
    if (estadoRaw == null) return null;
    return Arrays.stream(values())
        .filter(e -> e.name().equalsIgnoreCase(estadoRaw.trim()))
        .findFirst()
        .orElse(null);
  }

  public static List<EstadoDonacionViewOption> opcionesSeleccionables() {
    return Arrays.stream(values())
        .filter(EstadoDonacionVista::isSeleccionableManual)
        .map(e -> new EstadoDonacionViewOption(e.name(), e.getLabel()))
        .toList();
  }
}
