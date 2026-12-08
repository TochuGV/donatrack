package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.ChoferDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import org.springframework.stereotype.Component;

@Component
public class CamionMapper {
  public CamionResponse toResponse(Camion camion){
    if (camion == null) {
      return null;
    }
    return new CamionResponse(
        camion.getId() != null ? camion.getId().toHexString() : null,
        camion.getPatente(),
        this.toDto(camion.getCapacidadEnVolumen()),
        this.toDto(camion.getAltura()),
        this.toDto(camion.getCapacidadDeCarga()),
        this.toDto(camion.getChofer()),
        camion.isDisponible()
    );
  }

  public MedidaDTO toDto(Medida medida){
    if (medida == null) return null;
    return new MedidaDTO(
        medida.getValor(),
        medida.getUnidad() != null ? medida.getUnidad().toString() : null
    );
  }

  public ChoferDTO toDto(Chofer chofer){
    return new ChoferDTO(
        chofer.getNombre(),
        chofer.getApellido()
    );
  }

  public Camion toEntity(CamionRequest camionRequest) {
    return new Camion(
        camionRequest.patente(),
        this.toEntity(camionRequest.capacidadEnVolumen()),
        this.toEntity(camionRequest.altura()),
        this.toEntity(camionRequest.capacidadDeCarga()),
        this.toEntity(camionRequest.chofer())
    );
  }

  public Medida toEntity(MedidaDTO medidaDTO){
    return new Medida(
        medidaDTO.valor(),
        Unidad.valueOf(medidaDTO.unidad())
    );
  }

  public Chofer toEntity(ChoferDTO choferDTO){
    return new Chofer(
        choferDTO.nombre(),
        choferDTO.apellido()
    );
  }

}
