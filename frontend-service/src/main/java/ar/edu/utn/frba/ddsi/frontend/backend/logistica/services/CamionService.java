package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Service
@RequiredArgsConstructor
public class CamionService {

  private final WebApiCallerService webApiCallerService;

  @Value("${logistica.service.url}/camiones")
  private String backendUrl;

  public PageResponse<CamionResponse> findAll(Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();;
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<CamionResponse>>() {});
  }

  public CamionResponse findById(String id) {
    return webApiCallerService.get(backendUrl + "/" + id, CamionResponse.class);
  }

  public CamionResponse create(CamionRequest request) {
    return webApiCallerService.post(backendUrl, request, CamionResponse.class);
  }

  public CamionResponse update(String id, CamionUpdateRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, CamionResponse.class);
  }

  public void delete(String id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }

  // Obtiene la lista completa de camiones mapeada a CamionDTO con la ruta asignada (si corresponde)
  /*public List<CamionDTO> listarCamionesConRutas(List<RutaResponse> rutas) {
    Map<String, RutaResponse> rutasPorPatente = (rutas != null)
        ? rutas.stream()
            .filter(r -> r.camionAsociado() != null && r.camionAsociado().patente() != null)
            .collect(Collectors.toMap(
                r -> r.camionAsociado().patente().trim().toUpperCase(Locale.ROOT),
                r -> r,
                (existente, reemplazo) -> existente
            ))
        : Collections.emptyMap();

    List<CamionResponse> respuestas = findAll();
    return respuestas.stream()
        .map(camion -> mapearACamionDTO(camion, rutasPorPatente))
        .toList();
  }

  public List<CamionDTO> listarCamiones() {
    return listarCamionesConRutas(Collections.emptyList());
  }*/
  public List<CamionDTO> mapearCamiones(List<CamionResponse> camiones) {
    return camiones.stream()
        .map(this::mapearACamionDTO)
        .toList();
  }

  // Actualiza la firma y lógica de mapearACamionDTO
  private CamionDTO mapearACamionDTO(CamionResponse r) {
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

    // Retiramos la lógica de rutas, quedan en nulo.
    // El frontend ya maneja los nulos correctamente ocultando la UI pertinente.
    String rutaId = null;
    String rutaDestino = null;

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

  // Obtiene los KPIs agregados de la flota calculados en el backend
  public MetricasFlotaDTO obtenerMetricasFlota() {
    MetricasCamionesResponse res = webApiCallerService.get(backendUrl + "/metricas", MetricasCamionesResponse.class);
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

  // Registra un nuevo camión construyendo el CamionRequest con los DTOs de medida y chofer.
  public CamionResponse registrarCamion(CamionAltaForm form) {
    MedidaDTO volumen = new MedidaDTO(form.volumen(), "METROS_CUBICOS");
    MedidaDTO carga = new MedidaDTO(form.carga(), "KILOGRAMOS");
    MedidaDTO altura = new MedidaDTO(form.altura(), "METROS");
    ChoferDTO chofer = new ChoferDTO(form.choferNombre().trim(), form.choferApellido().trim());

    CamionRequest request = new CamionRequest(
        form.patente().trim().toUpperCase(Locale.ROOT),
        volumen,
        altura,
        carga,
        chofer
    );

    return create(request);
  }

  public CamionResponse actualizarCamion(String id, CamionEdicionForm form) {
    ChoferDTO chofer = new ChoferDTO(form.choferNombre().trim(), form.choferApellido().trim());
    boolean disponible = Boolean.TRUE.equals(form.disponible());
    CamionUpdateRequest request = new CamionUpdateRequest(chofer, disponible);

    return update(id, request);
  }

  private CamionDTO mapearACamionDTO(CamionResponse r, Map<String, RutaResponse> rutasMap) {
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
          ParadaDTO primeraParada = ruta.paradas().get(0);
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
    DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("es", "AR"));
    symbols.setGroupingSeparator('.');
    symbols.setDecimalSeparator(',');

    if (valor == Math.floor(valor)) {
      DecimalFormat df = new DecimalFormat("#,##0", symbols);
      return df.format(valor);
    } else {
      DecimalFormat df = new DecimalFormat("#,##0.0", symbols);
      return df.format(valor);
    }
  }
}
