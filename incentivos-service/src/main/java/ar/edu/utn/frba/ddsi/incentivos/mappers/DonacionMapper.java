package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import org.springframework.stereotype.Component;

@Component
public class DonacionMapper {
  public Donacion toEntity(DonacionResponse donacionResponse) {
    boolean exitosa = "ENTREGADA".equalsIgnoreCase(donacionResponse.estadoDonacion());
    return new Donacion(
        donacionResponse.idDonacion(),
        donacionResponse.fechaRegistro(),
        donacionResponse.cantidad(),
        donacionResponse.categoria(),
        exitosa
    );
  }
}
