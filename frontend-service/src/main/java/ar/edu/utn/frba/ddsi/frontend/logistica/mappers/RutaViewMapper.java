package ar.edu.utn.frba.ddsi.frontend.logistica.mappers;

import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.ParadaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RegistroEstadoRutaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RutaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.SolicitudRutaDTO;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Mapper desacoplado encargado de transformar las respuestas del microservicio
 * de logística a DTOs de presentación optimizados para Thymeleaf.
 */
@Component
public class RutaViewMapper {

  private static final DateTimeFormatter FECHA_HORA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");
  private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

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

    int cantidadParadas = r.paradas() != null ? r.paradas().size() : 0;
    String primerDestino = "Sin paradas";
    if (r.paradas() != null && !r.paradas().isEmpty()) {
      ParadaDTO p0 = r.paradas().get(0);
      if (p0.entregaAsociada() != null && p0.entregaAsociada().direccion() != null) {
        primerDestino = p0.entregaAsociada().direccion().calle() + " " + p0.entregaAsociada().direccion().altura();
      } else {
        primerDestino = "Parada #" + p0.numero();
      }
    }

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
      RegistroEstadoRutaDTO ultimo = r.historialEstadosRuta().get(r.historialEstadosRuta().size() - 1);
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
        distanciaStr,
        duracionStr,
        horarioEstimado,
        estadoRaw,
        estadoTexto,
        primerDestino
    );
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
    DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("es", "AR"));
    symbols.setDecimalSeparator(',');
    DecimalFormat df = new DecimalFormat("#,##0.0", symbols);
    String valorFormateado = df.format(medida.valor());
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
