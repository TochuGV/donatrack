package ar.edu.utn.frba.ddsi.frontend.web.admin.mappers;

import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.RegistroEstadoEntregaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.EntregaRutaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.ParadaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.RegistroEstadoRutaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.RutaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.SolicitudRutaDTO;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Component
public class RutaViewMapper {

  private static final DateTimeFormatter FECHA_HORA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");
  private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");
  private static final DecimalFormatSymbols SYMBOLS_AR = DecimalFormatSymbols.getInstance(Locale.of("es", "AR"));
  private static final ThreadLocal<DecimalFormat> DF_DISTANCIA = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.0", SYMBOLS_AR));

  public List<RutaViewDTO> toViewList(List<RutaResponse> rutas) {
    if (rutas == null) {
      return Collections.emptyList();
    }
    return rutas.stream()
        .map(this::toView)
        .toList();
  }

  public RutaViewDTO toView(RutaResponse r) {
    String patente = r.camionAsociado() != null && r.camionAsociado().patente() != null
        ? r.camionAsociado().patente()
        : "Sin asignar";

    String chofer = "Sin chofer";
    if (r.camionAsociado() != null && r.camionAsociado().chofer() != null) {
      chofer = (r.camionAsociado().chofer().nombre() + " " + r.camionAsociado().chofer().apellido()).trim();
    }

    List<ParadaDTO> paradasOrdenadas = r.paradas() == null
        ? Collections.emptyList()
        : r.paradas().stream()
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(ParadaDTO::numero, Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();

    int cantidadParadas = paradasOrdenadas.size();
    String primerDestino = "Sin paradas";
    if (!paradasOrdenadas.isEmpty()) {
      ParadaDTO p0 = paradasOrdenadas.getFirst();
      if (p0.entregaAsociada() != null && p0.entregaAsociada().direccion() != null) {
        primerDestino = formatearCalleAltura(p0.entregaAsociada().direccion());
      } else {
        primerDestino = "Parada #" + (p0.numero() != null ? p0.numero() : 1);
      }
    }

    List<EntregaRutaViewDTO> entregas = mapearEntregas(paradasOrdenadas);
    int cantidadDonaciones = entregas.stream()
        .mapToInt(e -> e.donacionIds() != null ? e.donacionIds().size() : 0)
        .sum();

    String distanciaStr = formatearDistancia(r.distancia());
    String duracionStr = r.duracionEnMinutos() != null ? r.duracionEnMinutos() + " min" : "-";

    String horarioEstimado = "-";
    if (r.tiempoInicioEstimado() != null && r.tiempoFinalEstimado() != null) {
      horarioEstimado = r.tiempoInicioEstimado().format(HORA_FMT) + " - " +
          r.tiempoFinalEstimado().format(HORA_FMT) + " hs";
    }

    // Resolver estado más reciente del historial
    String estadoRaw = "PENDIENTE";
    if (r.historialEstadosRuta() != null && !r.historialEstadosRuta().isEmpty()) {
      RegistroEstadoRutaDTO ultimo = r.historialEstadosRuta().getLast();
      if (ultimo.estadoRuta() != null) {
        estadoRaw = ultimo.estadoRuta();
      }
    }

    String estadoTexto = switch (estadoRaw.toUpperCase(Locale.ROOT)) {
      case "EN_PROCESO" -> "En Proceso";
      case "FINALIZADA" -> "Finalizada";
      case "PENDIENTE" -> "Pendiente";
      default -> estadoRaw;
    };

    return new RutaViewDTO(
        r.id(),
        patente,
        chofer,
        cantidadParadas,
        cantidadDonaciones,
        distanciaStr,
        duracionStr,
        horarioEstimado,
        estadoRaw,
        estadoTexto,
        primerDestino,
        entregas
    );
  }

  private List<EntregaRutaViewDTO> mapearEntregas(List<ParadaDTO> paradas) {
    if (paradas == null || paradas.isEmpty()) {
      return Collections.emptyList();
    }
    List<EntregaRutaViewDTO> resultado = new ArrayList<>(paradas.size());
    for (int i = 0; i < paradas.size(); i++) {
      ParadaDTO parada = paradas.get(i);
      int numeroParada = parada.numero() != null ? parada.numero() : (i + 1);
      String horaLlegada = parada.horaDeLlegada() != null
          ? parada.horaDeLlegada().format(HORA_FMT) + " hs"
          : "-";

      EntregaResponse entrega = parada.entregaAsociada();
      if (entrega == null) {
        resultado.add(new EntregaRutaViewDTO(
            numeroParada,
            "Sin ID",
            "Entidad no informada",
            "Destino no disponible",
            horaLlegada,
            "PENDIENTE",
            Collections.emptyList()
        ));
        continue;
      }

      String entregaId = (entrega.id() != null && !entrega.id().isBlank())
          ? entrega.id().trim()
          : "Sin ID";

      String entidadNombre = resolverEntidadNombre(entrega.donaciones());
      String direccionFormateada = formatearDireccionCompleta(entrega.direccion(), entrega.ubicacion());

      String estadoEntrega = "PENDIENTE";
      List<RegistroEstadoEntregaDTO> historial = entrega.historialRegistroEstadoEntrega();
      if (historial != null && !historial.isEmpty()) {
        RegistroEstadoEntregaDTO ultimo = historial.getLast();
        if (ultimo != null && ultimo.estadoEntrega() != null && !ultimo.estadoEntrega().isBlank()) {
          estadoEntrega = ultimo.estadoEntrega().trim();
        }
      }

      List<Long> donacionIds = mapearDonacionIds(entrega.donaciones());

      resultado.add(new EntregaRutaViewDTO(
          numeroParada,
          entregaId,
          entidadNombre,
          direccionFormateada,
          horaLlegada,
          estadoEntrega,
          donacionIds
      ));
    }
    return resultado;
  }

  private String resolverEntidadNombre(List<DonacionDTO> donaciones) {
    if (donaciones == null || donaciones.isEmpty()) {
      return "Entidad no informada";
    }
    return donaciones.stream()
        .filter(Objects::nonNull)
        .map(DonacionDTO::contactoEntidad)
        .filter(c -> c != null && c.alias() != null && !c.alias().isBlank())
        .map(c -> c.alias().trim())
        .findFirst()
        .orElse("Entidad no informada");
  }

  private List<Long> mapearDonacionIds(List<DonacionDTO> donaciones) {
    if (donaciones == null || donaciones.isEmpty()) {
      return Collections.emptyList();
    }
    return donaciones.stream()
        .filter(Objects::nonNull)
        .map(DonacionDTO::id)
        .filter(Objects::nonNull)
        .toList();
  }

  private String formatearCalleAltura(DireccionDTO dir) {
    String calle = dir.calle() != null ? dir.calle().trim() : "";
    String altura = dir.altura() != null ? String.valueOf(dir.altura()) : "";
    String combined = (calle + " " + altura).trim();
    return combined.isEmpty() ? "Destino no disponible" : combined;
  }

  private String formatearDireccionCompleta(DireccionDTO dir, UbicacionDTO ubicacion) {
    if (dir != null) {
      List<String> partes = new ArrayList<>();
      String calle = dir.calle() != null ? dir.calle().trim() : "";
      String altura = dir.altura() != null ? String.valueOf(dir.altura()) : "";
      String calleAltura = (calle + " " + altura).trim();
      if (!calleAltura.isEmpty()) {
        partes.add(calleAltura);
      }
      String ciudad = dir.ciudad() != null ? dir.ciudad().trim() : "";
      if (!ciudad.isEmpty()) {
        partes.add(ciudad);
      }
      String provincia = dir.provincia() != null ? dir.provincia().trim() : "";
      if (!provincia.isEmpty() && !provincia.equalsIgnoreCase(ciudad)) {
        partes.add(provincia);
      }
      if (!partes.isEmpty()) {
        return String.join(", ", partes);
      }
    }
    if (ubicacion != null && ubicacion.latitud() != null && ubicacion.longitud() != null) {
      return String.format(Locale.US, "%.4f, %.4f", ubicacion.latitud(), ubicacion.longitud());
    }
    return "Destino no disponible";
  }

  public List<SolicitudRutaDTO> toSolicitudViewList(List<RequestIdRutaResponse> requests) {
    if (requests == null) {
      return Collections.emptyList();
    }
    return requests.stream().map(req -> {
      String fechaHora = req.fechaConsulta() != null ? req.fechaConsulta().format(FECHA_HORA_FMT) : "Reciente";
      String estado = req.estadoActual() != null ? req.estadoActual() : "PENDIENTE";
      return new SolicitudRutaDTO(req.requestId(), fechaHora, estado);
    }).toList();
  }

  private String formatearDistancia(MedidaDTO medida) {
    if (medida == null || medida.valor() == null) {
      return "-";
    }
    String valorFormateado = DF_DISTANCIA.get().format(medida.valor());
    String simboloUnidad = resolverSimboloDistancia(medida.unidad());
    return valorFormateado + " " + simboloUnidad;
  }

  private String resolverSimboloDistancia(String unidadRaw) {
    if (unidadRaw == null) {
      return "km";
    }
    return switch (unidadRaw.trim().toUpperCase(Locale.ROOT)) {
      case "METROS", "M" -> "m";
      case "KILOMETROS", "KILOMETRO", "KM" -> "km";
      case "MILLAS", "MI" -> "mi";
      default -> unidadRaw;
    };
  }
}
