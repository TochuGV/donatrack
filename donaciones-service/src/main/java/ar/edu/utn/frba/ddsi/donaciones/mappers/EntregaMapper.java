package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.stereotype.Component;

@Component
public class EntregaMapper {
  public EntregaResponse toResponse(DonacionSegmentada donacion) {
    return new EntregaResponse(
        donacion.getIdDonacion(), //posiblemente sacarlo
        this.toDTO(donacion.getNecesidadAsignada().getEntidadBeneficiaria().getDireccion().getUbicacion()),
        this.toDTO(donacion.getNecesidadAsignada().getEntidadBeneficiaria().getDireccion()),
        donacion.obtenerVolumen().getValor(),
        donacion.obtenerPeso().getValor()
    );
  }

  public DireccionDTO toDTO(Direccion direccion){
    return new DireccionDTO(
        direccion.getCalle(),
        direccion.getAltura(),
        direccion.getCiudad(),
        direccion.getProvincia(),
        direccion.getPais()
    );
  }

  public UbicacionDTO toDTO(Ubicacion ubicacion){
    return new UbicacionDTO(
        ubicacion.getLatitud(),
        ubicacion.getLongitud()
    );
  }
}
