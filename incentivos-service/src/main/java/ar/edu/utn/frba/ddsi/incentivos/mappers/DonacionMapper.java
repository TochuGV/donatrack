package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import org.springframework.stereotype.Component;

@Component
public class DonacionMapper {
  public Donacion toEntity(DonacionDTO donacionDTO) {
    return new Donacion(
        donacionDTO.idDonacion(),
        donacionDTO.fechaRegistro(),
        donacionDTO.cantidad(),
        donacionDTO.categoria(),
        donacionDTO.subcategoria(),
        true
    );
  }
}
