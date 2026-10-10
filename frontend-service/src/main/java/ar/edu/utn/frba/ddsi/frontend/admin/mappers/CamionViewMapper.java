package ar.edu.utn.frba.ddsi.frontend.admin.mappers;

import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionAltaForm;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionEdicionForm;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.ChoferDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.MetricasCamionesResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.MetricasFlotaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.ParadaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RutaResponse;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CamionViewMapper {

  private static final DecimalFormatSymbols SYMBOLS_AR = DecimalFormatSymbols.getInstance(Locale.of("es", "AR"));
  private static final ThreadLocal<DecimalFormat> DF_ENTERO = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0", SYMBOLS_AR));
  private static final ThreadLocal<DecimalFormat> DF_DECIMAL = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.0", SYMBOLS_AR));

  public List<CamionDTO> toViewList(List<CamionResponse> camiones, List<RutaResponse> rutas) {
    if (camiones == null) {
      return Collections.emptyList();
    }
    Map<String, RutaResponse> rutasPorPatente = (rutas != null)
        ? rutas.stream()
            .filter(r -> r.camionAsociado() != null && r.camionAsociado().patente() != null)
            .collect(Collectors.toMap(
                r -> r.camionAsociado().patente().trim().toUpperCase(Locale.ROOT),
                r -> r,
                (existente, reemplazo) -> existente
            ))
        : Collections.emptyMap();

    return camiones.stream()
        .map(camion -> toView(camion, rutasPorPatente))
        .toList();
  }

  public CamionDTO toView(CamionResponse r, Map<String, RutaResponse> rutasMap) {
    String choferNombre = r.chofer() != null && r.chofer().nombre() != null ? r.chofer().nombre() : "";
    String choferApellido = r.chofer() != null && r.chofer().apellido() != null ? r.chofer().apellido() : "";
    String choferCompleto = (choferNombre + " " + choferApellido).trim();
    if (choferCompleto.isEmpty()) {
      choferCompleto = "Sin chofer asignado";
    }

    Double volumenVal = r.capacidadEnVolumen() != null ? r.capacidadEnVolumen().valor() : null;
    Double cargaVal = r.capacidadDeCarga() != null ? r.capacidadDeCarga().valor() : null;
    Double alturaVal = r.altura() != null ? r.altura().valor() : null;

    String volumenStr = formatearMedida(r.capacidadEnVolumen(), "m³");
    String cargaStr = formatearMedida(r.capacidadDeCarga(), "kg");
    String alturaStr = formatearMedida(r.altura(), "m");

    boolean disponible = r.disponible();
    String estadoTexto = disponible ? "Disponible" : "En ruta";

    String rutaId = null;
    String rutaDestino = null;

    if (r.patente() != null && rutasMap != null && !rutasMap.isEmpty()) {
      RutaResponse ruta = rutasMap.get(r.patente().trim().toUpperCase(Locale.ROOT));
      if (ruta != null) {
        rutaId = ruta.id();
        if (ruta.paradas() != null && !ruta.paradas().isEmpty()) {
          ParadaDTO primeraParada = ruta.paradas().getFirst();
          if (primeraParada.entregaAsociada() != null && primeraParada.entregaAsociada().direccion() != null) {
            rutaDestino = "→ " + primeraParada.entregaAsociada().direccion().calle() + " " +
                primeraParada.entregaAsociada().direccion().altura();
          } else {
            rutaDestino = "→ Parada #" + primeraParada.numero();
          }
        }
      }
    }

    return new CamionDTO(
        r.id(),
        r.patente(),
        choferCompleto,
        choferNombre,
        choferApellido,
        volumenStr,
        cargaStr,
        alturaStr,
        disponible,
        estadoTexto,
        volumenVal,
        cargaVal,
        alturaVal,
        rutaId,
        rutaDestino
    );
  }

  public MetricasFlotaDTO toMetricasFlotaDTO(MetricasCamionesResponse res) {
    if (res == null) {
      return new MetricasFlotaDTO(0, 0, 0, "0 kg", "0 m³");
    }

    String cargaFormateada = formatearNumero(res.capacidadCargaTotal()) + " kg";
    String volumenFormateado = formatearNumero(res.capacidadVolumenTotal()) + " m³";

    return new MetricasFlotaDTO(
        (int) res.totalCamiones(),
        (int) res.disponibles(),
        (int) res.enRuta(),
        cargaFormateada,
        volumenFormateado
    );
  }

  public CamionRequest toRequest(CamionAltaForm form) {
    MedidaDTO volumen = new MedidaDTO(form.volumen(), "METROS_CUBICOS");
    MedidaDTO carga = new MedidaDTO(form.carga(), "KILOGRAMOS");
    MedidaDTO altura = new MedidaDTO(form.altura(), "METROS");
    ChoferDTO chofer = new ChoferDTO(form.choferNombre().trim(), form.choferApellido().trim());

    return new CamionRequest(
        form.patente().trim().toUpperCase(Locale.ROOT),
        volumen,
        altura,
        carga,
        chofer
    );
  }

  public CamionUpdateRequest toUpdateRequest(CamionEdicionForm form) {
    ChoferDTO chofer = new ChoferDTO(form.choferNombre().trim(), form.choferApellido().trim());
    boolean disponible = Boolean.TRUE.equals(form.disponible());
    return new CamionUpdateRequest(chofer, disponible);
  }

  private String formatearMedida(MedidaDTO medida, String unidadFallback) {
    if (medida == null || medida.valor() == null) {
      return "-";
    }

    String simbolo = resolverSimboloUnidad(medida.unidad(), unidadFallback);
    return formatearNumero(medida.valor()) + " " + simbolo;
  }

  private String resolverSimboloUnidad(String unidadRaw, String fallback) {
    if (unidadRaw == null || unidadRaw.isBlank()) {
      return fallback;
    }

    return switch (unidadRaw.toUpperCase(Locale.ROOT)) {
      case "METROS_CUBICOS", "M3" -> "m³";
      case "KILOGRAMOS", "KG" -> "kg";
      case "METROS", "M" -> "m";
      default -> unidadRaw;
    };
  }

  private String formatearNumero(double valor) {
    if (valor == Math.floor(valor)) {
      return DF_ENTERO.get().format(valor);
    } else {
      return DF_DECIMAL.get().format(valor);
    }
  }
}
