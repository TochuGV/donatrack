package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.ContactoEntregaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import org.springframework.stereotype.Component;

@Component
public class EntregaMapper {
  public EntregaResponse toResponse(DonacionSegmentada donacion, MedioContacto medioContactoDonante) {
    String aliasDonante = donacion.getLoteDonacion().getDonanteHumano() != null ? // TODO: mover al service
        donacion.getLoteDonacion().getDonanteHumano().getNombre() + donacion.getLoteDonacion().getDonanteHumano().getApellido(): // TODO: mover al service
        donacion.getLoteDonacion().getDonanteJuridico().getRazonSocial();// TODO: mover al service
    String tipoContactoDonante = donacion.getLoteDonacion().getDonanteHumano() != null ? "DONANTE_HUMANO" : "DONANTE_JURIDICO";
    EntidadBeneficiaria destinatario = donacion.getNecesidadAsignada().getEntidadBeneficiaria(); // TODO: mover al service
    ContactoEntregaDTO contactoDonante = new ContactoEntregaDTO(tipoContactoDonante,aliasDonante, this.toDTO(medioContactoDonante));
    ContactoEntregaDTO contactoEntidad = new ContactoEntregaDTO("ENTIDAD_BENEFICIARIA", destinatario.getRazonSocial(), this.toDTO(destinatario.obtenerRepresentantes().getFirst().getMedioContacto()));
    return new EntregaResponse(
        donacion.getId(),
        contactoDonante,
        contactoEntidad,
        this.toDTO(destinatario.getDireccion().getUbicacion()),
        this.toDTO(destinatario.getDireccion()),
        donacion.obtenerVolumen().getValor()/1000000,
        donacion.obtenerPeso().getValor()
    );
  }
  public MedioContactoDTO toDTO(MedioContacto medioContacto) {
    return new MedioContactoDTO(
        medioContacto.getTipo().name(),
        medioContacto.getValor()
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
