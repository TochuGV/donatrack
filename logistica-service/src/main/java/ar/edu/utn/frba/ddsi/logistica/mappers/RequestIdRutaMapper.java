package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import org.springframework.stereotype.Component;

@Component
public class RequestIdRutaMapper {
  public RequestIdRuta toEntity (RequestIdRutaResponse requestIdRutaResponse) {
    return new RequestIdRuta(
      requestIdRutaResponse.requestId()
    );
  }

  public RequestIdRutaResponse toResponse (RequestIdRuta requestIdRuta) {
    return new RequestIdRutaResponse(
      requestIdRuta.getId(),
      requestIdRuta.estadoActual().getEstadoRequestIdRuta().toString(),
      requestIdRuta.estadoActual().getFecha()
    );
  }
}
