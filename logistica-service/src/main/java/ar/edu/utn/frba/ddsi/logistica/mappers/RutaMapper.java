package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.ChoferDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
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
/*
  public RutaResponse toResponse(Ruta ruta) {
    return new RutaResponse(
        ruta.getId(),
        ruta.getParadas(),
        ruta.isCompletada(),
        this.toResponse(ruta.getCamionAsociado()),

    )
  }*/

  private CamionResponse toResponse(Camion camion){
    return new CamionResponse(
        camion.getId(),
        camion.getPatente(),
        this.toDto(camion.getCapacidadDeCarga()),
        this.toDto(camion.getCapacidadDeCarga()),
        this.toDto(camion.getCapacidadDeCarga()),
        this.toDto(camion.getChofer()),
        camion.isDisponible()
    );
  }

  private MedidaDTO toDto(Medida medida){
    return new MedidaDTO(
        medida.getValor(),
        medida.getUnidad().toString()
    );
  }

  private ChoferDTO toDto(Chofer chofer){
    return new ChoferDTO(
        chofer.getNombre(),
        chofer.getApellido()
    );
  }
}
