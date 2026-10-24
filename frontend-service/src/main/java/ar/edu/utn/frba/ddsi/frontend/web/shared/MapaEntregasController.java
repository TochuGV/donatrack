package ar.edu.utn.frba.ddsi.frontend.web.shared;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MapaEntregasController {
  private static final Logger LOGGER = LoggerFactory.getLogger(MapaEntregasController.class);
  private static final double MARGEN_MAPA = 12.0;

  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping({"/mapa-entidades", "/mapa-entregas", "/views/mapa-entregas.html"})
  public String mostrarMapaEntregas(Model model) {
    List<EntidadBeneficiariaResponse> entidades = List.of();
    String errorMapa = null;

    try {
      entidades = entidadBeneficiariaService.findAll();
    } catch (Exception ex) {
      LOGGER.warn("No se pudieron cargar las entidades para el mapa: {}", ex.getMessage());
      errorMapa = "No se pudieron cargar las entidades. Intente nuevamente más tarde.";
    }

    List<EntidadEnMapa> entidadesEnMapa = posicionarEntidades(entidades);

    model.addAttribute("entidades", entidadesEnMapa);
    model.addAttribute("cantidadEntidades", entidadesEnMapa.size());
    model.addAttribute("cantidadEntidadesConUbicacion",
      entidadesEnMapa.stream().filter(EntidadEnMapa::tieneUbicacion).count());
    model.addAttribute("errorMapa", errorMapa);
    return "mapa-entregas";
  }

  private List<EntidadEnMapa> posicionarEntidades(List<EntidadBeneficiariaResponse> entidades) {
    List<EntidadBeneficiariaResponse> ubicadas = entidades.stream()
      .filter(entidad -> coordenadasValidas(entidad.ubicacion()))
      .toList();
    double minLatitud = ubicadas.stream().mapToDouble(e -> e.ubicacion().latitud()).min().orElse(0.0);
    double maxLatitud = ubicadas.stream().mapToDouble(e -> e.ubicacion().latitud()).max().orElse(0.0);
    double minLongitud = ubicadas.stream().mapToDouble(e -> e.ubicacion().longitud()).min().orElse(0.0);
    double maxLongitud = ubicadas.stream().mapToDouble(e -> e.ubicacion().longitud()).max().orElse(0.0);

    return entidades.stream()
      .sorted(Comparator.comparing(EntidadBeneficiariaResponse::razonSocial,
        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
      .map(entidad -> {
        UbicacionDTO ubicacion = entidad.ubicacion();
        boolean tieneUbicacion = coordenadasValidas(ubicacion);
        String top = tieneUbicacion
          ? porcentaje(maxLatitud - ubicacion.latitud(), maxLatitud - minLatitud)
          : null;
        String left = tieneUbicacion
          ? porcentaje(ubicacion.longitud() - minLongitud, maxLongitud - minLongitud)
          : null;

        return new EntidadEnMapa(
          entidad.id(),
          entidad.razonSocial() == null ? "Entidad beneficiaria" : entidad.razonSocial(),
          direccion(entidad),
          entidad.telefono() == null || entidad.telefono().isBlank()
            ? "Teléfono no informado" : entidad.telefono(),
          tieneUbicacion
            ? String.format(Locale.ROOT, "%.5f, %.5f", ubicacion.latitud(), ubicacion.longitud())
            : "Ubicación no informada",
          tieneUbicacion,
          top,
          left);
      })
      .toList();
  }

  private boolean coordenadasValidas(UbicacionDTO ubicacion) {
    return ubicacion != null && ubicacion.latitud() != null && ubicacion.longitud() != null
      && Double.isFinite(ubicacion.latitud()) && Double.isFinite(ubicacion.longitud());
  }

  private String porcentaje(double valor, double rango) {
    double normalizado = rango == 0.0 ? 0.5 : valor / rango;
    double posicion = MARGEN_MAPA + normalizado * (100.0 - 2.0 * MARGEN_MAPA);
    return String.format(Locale.ROOT, "%.2f%%", posicion);
  }

  private String direccion(EntidadBeneficiariaResponse entidad) {
    if (entidad.direccion() == null) return "Dirección no informada";
    var direccion = entidad.direccion();
    List<String> partes = new ArrayList<>();
    if (direccion.calle() != null && !direccion.calle().isBlank()) partes.add(direccion.calle());
    if (direccion.altura() != null) partes.add(direccion.altura().toString());
    if (direccion.ciudad() != null && !direccion.ciudad().isBlank()) partes.add(direccion.ciudad());
    if (direccion.provincia() != null && !direccion.provincia().isBlank()) partes.add(direccion.provincia());
    return partes.isEmpty() ? "Dirección no informada" : String.join(", ", partes);
  }

  public record EntidadEnMapa(
    Long id,
    String nombre,
    String direccion,
    String telefono,
    String coordenadas,
    boolean tieneUbicacion,
    String top,
    String left
  ) {}
}
