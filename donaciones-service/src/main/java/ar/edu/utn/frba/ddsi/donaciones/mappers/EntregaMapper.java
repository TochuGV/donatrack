package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.stereotype.Component;

@Component
public class EntregaMapper {
  public EntregaResponse toResponse(DonacionSegmentada donacion, MedioContacto contactoDonante) {
    EntidadBeneficiaria destinatario = donacion.getNecesidadAsignada().getEntidadBeneficiaria();
    return new EntregaResponse(
        donacion.getIdDonacion(), //posiblemente sacarlo
        this.toDTO(contactoDonante),
        this.toDTO(destinatario.obtenerRepresentantes().getFirst().getMedioContacto()),
        this.toDTO(destinatario.getDireccion().getUbicacion()),
        this.toDTO(destinatario.getDireccion()),
        donacion.obtenerVolumen().getValor(),
        donacion.obtenerPeso().getValor()
    );
  }
  public MedioContactoDTO toDTO(MedioContacto medioContacto) {
    return new MedioContactoDTO(
        medioContacto.getValor(),
        medioContacto.getTipo().name()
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
