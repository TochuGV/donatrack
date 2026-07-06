package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class RutaMapper {

  public Ruta toEntity(RoutingResponse.Route ruta, Camion camion){
    return new Ruta(
        ruta.stops().stream().map(this::toEntity).toList(),
        camion,
        new Medida(ruta.totalDistanceKm() * 1000, Unidad.METROS),
        ruta.totalDurationMins(),
        LocalDateTime.ofInstant(ruta.estimatedStartTime(), ZoneOffset.UTC),
        LocalDateTime.ofInstant(ruta.estimatedEndTime(), ZoneOffset.UTC)
    );
  }

  public Parada toEntity(RoutingResponse.Stop paradaDTO){
    return new Parada(
        paradaDTO.stopNumber(),
        LocalDateTime.ofInstant(paradaDTO.estimatedArrivalTime(), ZoneOffset.UTC),
        Long.parseLong(paradaDTO.deliveryCode())
    );
  }
}
