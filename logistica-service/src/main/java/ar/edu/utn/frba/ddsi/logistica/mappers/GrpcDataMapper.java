package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ContactoEntregaProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.EntregaResponseProto;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.DonacionEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.ContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.MedioContactoDTO;
import org.springframework.stereotype.Component;

@Component
public class GrpcDataMapper {
  public DonacionEntregaDTO mapToDto(EntregaResponseProto proto) {
    return new DonacionEntregaDTO(
        proto.getDonacionId(),
        proto.hasContactoDonante() ? mapContacto(proto.getContactoDonante()) : null,
        proto.hasContactoEntidad() ? mapContacto(proto.getContactoEntidad()) : null,
        proto.hasIdDonanteHumano() ? proto.getIdDonanteHumano() : null,
        proto.hasIdDonanteJuridico() ? proto.getIdDonanteJuridico() : null,
        proto.hasIdEntidad() ? proto.getIdEntidad() : null,
        proto.hasUbicacion()
            ? new UbicacionDTO(proto.getUbicacion().getLatitud(), proto.getUbicacion().getLongitud())
            : null,
        proto.hasDireccion()
            ? new DireccionDTO(
            proto.getDireccion().getCalle(),
            proto.getDireccion().getAltura(),
            proto.getDireccion().getCiudad(),
            proto.getDireccion().getProvincia(),
            proto.getDireccion().getPais())
            : null,
        proto.hasVolumen() ? proto.getVolumen() : null,
        proto.hasPeso() ? proto.getPeso() : null
    );
  }

  private ContactoDTO mapContacto(ContactoEntregaProto c) {
    MedioContactoDTO medio = c.hasContacto()
        ? new MedioContactoDTO(c.getContacto().getTipo(), c.getContacto().getValor())
        : null;
    return new ContactoDTO(c.getId(), c.getTipoContacto(), c.getAlias(), medio);
  }
}
