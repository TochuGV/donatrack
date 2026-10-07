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
    var donanteHumano = donacion.getLoteDonacion().getDonanteHumano();
    var donanteJuridico = donacion.getLoteDonacion().getDonanteJuridico();
    Long idDonanteHumano = donanteHumano == null ? null : donanteHumano.getId();
    Long idDonanteJuridico = donanteJuridico == null ? null : donanteJuridico.getId();
    Long idDonante = donanteHumano != null ? idDonanteHumano : idDonanteJuridico;
    String aliasDonante = donanteHumano != null
        ? donanteHumano.getNombre() + donanteHumano.getApellido()
        : donanteJuridico.getRazonSocial();
    String tipoContactoDonante = donanteHumano != null ? "DONANTE_HUMANO" : "DONANTE_JURIDICO";
    EntidadBeneficiaria entidad = donacion.getNecesidadAsignada().getEntidadBeneficiaria();
    ContactoEntregaDTO contactoDonante = new ContactoEntregaDTO(
        idDonante,
        tipoContactoDonante,
        aliasDonante,
        this.toDTO(medioContactoDonante)
    );
    ContactoEntregaDTO contactoEntidad = new ContactoEntregaDTO(
        entidad.getId(),
        "ENTIDAD_BENEFICIARIA",
        entidad.getRazonSocial(),
        this.toDTO(entidad.obtenerRepresentantes().getFirst().getMedioContacto())
    );

    return new EntregaResponse(
        donacion.getId(),
        contactoDonante,
        contactoEntidad,
        idDonanteHumano,
        idDonanteJuridico,
        entidad.getId(),
        this.toDTO(entidad.getDireccion().getUbicacion()),
        this.toDTO(entidad.getDireccion()),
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
