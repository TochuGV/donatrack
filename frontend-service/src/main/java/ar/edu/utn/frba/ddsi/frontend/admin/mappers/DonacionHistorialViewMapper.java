package ar.edu.utn.frba.ddsi.frontend.admin.mappers;

import ar.edu.utn.frba.ddsi.frontend.admin.dto.DonacionHistorialViewDTO;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.EstadoDonacionViewOption;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.EstadoDonacionVista;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.MetricasDonacionesViewDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.MetricasDonacionesResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Component
public class DonacionHistorialViewMapper {

  private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final String DEFAULT_SUBCATEGORIA = "Bienes";
  private static final String DEFAULT_DONANTE = "Donante Registrado";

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

    EstadoDonacionVista vista = EstadoDonacionVista.desdeString(estadoRaw);
    String estadoLabel = vista != null ? vista.getLabel() : (estadoRaw != null ? estadoRaw : "Desconocido");
    String estadoBadgeClass = vista != null ? vista.getBadgeClass() : "badge-info";
    boolean puedeEditar = vista != null && vista.isEditable();

    String fechaRegistro = formatearFecha(response.fechaRegistro());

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
      return new MetricasDonacionesViewDTO(0, 0, 0, 0, "0,0%");
    }
    String porcentaje = String.format(Locale.of("es", "AR"), "%.1f%%", metricas.porcentajeEntregadas());
    return new MetricasDonacionesViewDTO(
        metricas.totalPeriodo(),
        metricas.entregadas(),
        metricas.enDeposito(),
        metricas.vencidas(),
        porcentaje
    );
  }

  public List<EstadoDonacionViewOption> obtenerOpcionesEstado() {
    return EstadoDonacionVista.opcionesSeleccionables();
  }

  private String resolverDescripcion(DonacionResponse response) {
    if (response.lote() != null && response.lote().descripcion() != null && !response.lote().descripcion().isBlank()) {
      return response.lote().descripcion();
    }
    String subcat = response.subcategoria() != null ? response.subcategoria() : DEFAULT_SUBCATEGORIA;
    return (response.cantidad() != null ? response.cantidad() : 1) + " " + formatearUnidad(response.unidadDeMedida()) + " de " + subcat;
  }

  private String resolverDonante(DonacionResponse response) {
    if (response.lote() != null && response.lote().nombreDonante() != null && !response.lote().nombreDonante().isBlank()) {
      return response.lote().nombreDonante();
    }
    return DEFAULT_DONANTE;
  }

  private String formatearUnidad(String unidadRaw) {
    if (unidadRaw == null || unidadRaw.isBlank()) return "—";
    return switch (unidadRaw.trim().toUpperCase(Locale.ROOT)) {
      case "KILOGRAMOS", "KILOGRAMO", "KG" -> "Kilogramos";
      case "GRAMOS", "GRAMO", "G" -> "Gramos";
      case "LITROS", "LITRO", "L" -> "Litros";
      case "CENTIMETROS_CUB", "CM3" -> "cm³";
      case "M3", "METROS_CUB" -> "m³";
      case "UNIDADES", "UNIDAD", "U" -> "Unidades";
      default -> unidadRaw.trim();
    };
  }

  private String formatearFecha(LocalDateTime fecha) {
    if (fecha == null) return "-";
    return fecha.format(FECHA_FORMATTER);
  }
}
