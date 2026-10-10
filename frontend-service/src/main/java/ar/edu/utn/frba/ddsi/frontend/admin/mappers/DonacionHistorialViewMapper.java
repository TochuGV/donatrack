package ar.edu.utn.frba.ddsi.frontend.admin.mappers;

import ar.edu.utn.frba.ddsi.frontend.admin.dto.DonacionHistorialViewDTO;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.EstadoDonacionViewOption;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.MetricasDonacionesViewDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.MetricasDonacionesResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
public class DonacionHistorialViewMapper {

  private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final Set<String> ESTADOS_TERMINALES = Set.of("ENTREGADA", "ENTREGA_FALLIDA", "VENCIDA");

  public DonacionHistorialViewDTO toViewDTO(DonacionResponse response) {
    if (response == null) return null;

    Long id = response.id();
    String codigo = id != null ? "#DS-" + id : "#DS-0";
    String descripcion = resolverDescripcion(response);
    String categoria = response.categoria() != null ? response.categoria() : "-";
    String subcategoria = response.subcategoria() != null ? response.subcategoria() : "-";
    Integer cantidad = response.cantidad() != null ? response.cantidad() : 0;
    String unidadMedida = formatearUnidad(response.unidadDeMedida());
    String donante = resolverDonante(response);
    String estadoRaw = response.estadoDonacion() != null ? response.estadoDonacion() : "DESCONOCIDO";
    String estadoLabel = resolverLabelEstado(estadoRaw);
    String estadoBadgeClass = resolverBadgeClass(estadoRaw);
    String fechaRegistro = formatearFecha(response.fechaRegistro());
    boolean puedeEditar = !ESTADOS_TERMINALES.contains(estadoRaw);

    return new DonacionHistorialViewDTO(
        id,
        codigo,
        descripcion,
        categoria,
        subcategoria,
        cantidad,
        unidadMedida,
        donante,
        estadoRaw,
        estadoLabel,
        estadoBadgeClass,
        fechaRegistro,
        puedeEditar
    );
  }

  public List<DonacionHistorialViewDTO> toViewDTOList(List<DonacionResponse> responses) {
    if (responses == null) return List.of();
    return responses.stream().map(this::toViewDTO).toList();
  }

  public MetricasDonacionesViewDTO toMetricasViewDTO(MetricasDonacionesResponse metricas) {
    if (metricas == null) {
      return new MetricasDonacionesViewDTO(0, 0, 0, 0, "0.0%");
    }
    String porcentaje = String.format(Locale.US, "%.1f%%", metricas.porcentajeEntregadas());
    return new MetricasDonacionesViewDTO(
        metricas.totalPeriodo(),
        metricas.entregadas(),
        metricas.enDeposito(),
        metricas.vencidas(),
        porcentaje
    );
  }

  public List<EstadoDonacionViewOption> obtenerOpcionesEstado() {
    return List.of(
        new EstadoDonacionViewOption("EN_DEPOSITO", "En Depósito"),
        new EstadoDonacionViewOption("LISTA_PARA_ENTREGAR", "Lista para Entregar"),
        new EstadoDonacionViewOption("EN_TRASLADO", "En Traslado"),
        new EstadoDonacionViewOption("ENTREGADA", "Entregada"),
        new EstadoDonacionViewOption("ENTREGA_FALLIDA", "Entrega Fallida"),
        new EstadoDonacionViewOption("VENCIDA", "Vencida")
    );
  }

  private String resolverDescripcion(DonacionResponse response) {
    if (response.lote() != null && response.lote().descripcion() != null && !response.lote().descripcion().isBlank()) {
      return response.lote().descripcion();
    }
    String subcat = response.subcategoria() != null ? response.subcategoria() : "Bienes";
    return (response.cantidad() != null ? response.cantidad() : 1) + " " + formatearUnidad(response.unidadDeMedida()) + " de " + subcat;
  }

  private String resolverDonante(DonacionResponse response) {
    if (response.lote() != null && response.lote().nombreDonante() != null && !response.lote().nombreDonante().isBlank()) {
      return response.lote().nombreDonante();
    }
    return "Donante Registrado";
  }

  private String formatearUnidad(String unidadRaw) {
    if (unidadRaw == null || unidadRaw.isBlank()) return "Unidades";
    return switch (unidadRaw.toUpperCase()) {
      case "KILOGRAMOS", "KILOGRAMO", "KG" -> "Kilogramos";
      case "GRAMOS", "GRAMO", "G" -> "Gramos";
      case "LITROS", "LITRO", "L" -> "Litros";
      case "CENTIMETROS_CUB", "M3" -> "m³";
      default -> "Unidades";
    };
  }

  private String resolverLabelEstado(String estadoRaw) {
    if (estadoRaw == null) return "Desconocido";
    return switch (estadoRaw.toUpperCase()) {
      case "EN_DEPOSITO" -> "En Depósito";
      case "ASIGNACION_REALIZADA" -> "Asignación Realizada";
      case "LISTA_PARA_ENTREGAR" -> "Lista para Entregar";
      case "EN_TRASLADO" -> "En Traslado";
      case "ENTREGADA" -> "Entregada";
      case "ENTREGA_FALLIDA" -> "Entrega Fallida";
      case "VENCIDA" -> "Vencida";
      default -> estadoRaw;
    };
  }

  private String resolverBadgeClass(String estadoRaw) {
    if (estadoRaw == null) return "badge-info";
    return switch (estadoRaw.toUpperCase()) {
      case "EN_DEPOSITO" -> "badge-info";
      case "ASIGNACION_REALIZADA" -> "badge-info";
      case "LISTA_PARA_ENTREGAR" -> "badge-success";
      case "EN_TRASLADO" -> "badge-warning";
      case "ENTREGADA" -> "badge-success";
      case "ENTREGA_FALLIDA", "VENCIDA" -> "badge-danger";
      default -> "badge-info";
    };
  }

  private String formatearFecha(LocalDateTime fecha) {
    if (fecha == null) return "-";
    return fecha.format(FECHA_FORMATTER);
  }
}
