package ar.edu.utn.frba.ddsi.frontend.web.publico.mappers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.SliceResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DonacionRecibidaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResumenResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.DetalleEntregasMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.EntidadMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.EntregaMapaItemViewDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class MapaEntidadesViewMapper {

  public List<EntidadMapaViewDTO> toEntidadViewDTOList(List<EntidadBeneficiariaResumenResponse> entidades) {
    if (entidades == null) return List.of();
    return entidades.stream()
        .filter(Objects::nonNull)
        .map(this::toEntidadViewDTO)
        .toList();
  }

  public EntidadMapaViewDTO toEntidadViewDTO(EntidadBeneficiariaResumenResponse entidad) {
    DireccionDTO dir = entidad.direccion();
    UbicacionDTO ubi = entidad.ubicacion();

    return new EntidadMapaViewDTO(
        entidad.id(),
        entidad.razonSocial() != null ? entidad.razonSocial() : "Organización comunitaria",
        formatearDireccionCompleta(dir),
        resolverLocalidad(dir),
        ubi != null ? ubi.latitud() : null,
        ubi != null ? ubi.longitud() : null
    );
  }

  public DetalleEntregasMapaViewDTO toDetalleEntregasViewDTO(SliceResponse<DonacionRecibidaResponse> slice) {
    if (slice == null || slice.content() == null) {
      return new DetalleEntregasMapaViewDTO(false, List.of());
    }
    List<EntregaMapaItemViewDTO> items = slice.content().stream()
        .filter(Objects::nonNull)
        .map(this::toEntregaItemViewDTO)
        .toList();
    return new DetalleEntregasMapaViewDTO(slice.hasNext(), items);
  }

  public EntregaMapaItemViewDTO toEntregaItemViewDTO(DonacionRecibidaResponse donacion) {
    String descripcion = construirDescripcion(donacion);
    String fecha = donacion.fechaEntrega() != null ? donacion.fechaEntrega().toString() : null;
    String rawFotoUrl = donacion.foto() != null ? donacion.foto().url() : null;
    String fotoUrl = ImagenesUrl.normalizar(rawFotoUrl);

    return new EntregaMapaItemViewDTO(descripcion, fecha, fotoUrl);
  }

  private String construirDescripcion(DonacionRecibidaResponse donacion) {
    int cantidad = donacion.cantidad() != null ? donacion.cantidad() : 0;
    String nombreSub = (donacion.subcategoria() != null && !donacion.subcategoria().isBlank())
        ? donacion.subcategoria().trim().toLowerCase(Locale.ROOT)
        : "bienes";

    if ("PERECIBLE".equalsIgnoreCase(donacion.tipoProducto()) && donacion.unidadDeMedida() != null) {
      return switch (donacion.unidadDeMedida().trim().toUpperCase(Locale.ROOT)) {
        case "KILOGRAMOS", "KILOGRAMO", "KG" -> cantidad + " kg de " + nombreSub;
        case "LITROS", "LITRO", "L" -> cantidad + (cantidad == 1 ? " litro de " : " litros de ") + nombreSub;
        default -> cantidad + " " + nombreSub;
      };
    }

    return cantidad + " " + nombreSub;
  }

  private String formatearDireccionCompleta(DireccionDTO direccion) {
    if (direccion == null) return null;
    List<String> partes = new ArrayList<>();

    String calleAltura = "";
    if (direccion.calle() != null && !direccion.calle().isBlank()) {
      calleAltura = direccion.calle().trim();
    }
    if (direccion.altura() != null) {
      calleAltura = calleAltura.isEmpty()
          ? direccion.altura().toString()
          : calleAltura + " " + direccion.altura();
    }
    if (!calleAltura.isEmpty()) {
      partes.add(calleAltura);
    }
    if (direccion.ciudad() != null && !direccion.ciudad().isBlank()) {
      partes.add(direccion.ciudad().trim());
    }
    if (direccion.provincia() != null && !direccion.provincia().isBlank()
        && (direccion.ciudad() == null || !direccion.provincia().trim().equalsIgnoreCase(direccion.ciudad().trim()))) {
      partes.add(direccion.provincia().trim());
    }
    return partes.isEmpty() ? null : String.join(", ", partes);
  }

  private String resolverLocalidad(DireccionDTO direccion) {
    if (direccion == null) return null;
    if (direccion.ciudad() != null && !direccion.ciudad().isBlank()) {
      return direccion.ciudad().trim();
    }
    if (direccion.provincia() != null && !direccion.provincia().isBlank()) {
      return direccion.provincia().trim();
    }
    return null;
  }
}
