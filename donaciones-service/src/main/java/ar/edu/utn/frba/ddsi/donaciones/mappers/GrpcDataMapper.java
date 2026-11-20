package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.ContactoEntregaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ContactoEntregaProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DireccionProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.EntregaResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.LoteDeDonacionProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.MedioContactoProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.UbicacionProto;
import org.springframework.stereotype.Component;

@Component
public class GrpcDataMapper {
  public DonacionResponseProto mapDonacionToProto(DonacionResponse dto) {
    DonacionResponseProto.Builder builder = DonacionResponseProto.newBuilder()
        .setIdDonacion(dto.id() != null ? dto.id() : 0L)
        .setCategoria(dto.categoria() != null ? dto.categoria() : "")
        .setSubcategoria(dto.subcategoria() != null ? dto.subcategoria() : "")
        .setCantidad(dto.cantidad() != null ? dto.cantidad() : 0)
        .setUnidadDeMedida(dto.unidadDeMedida() != null ? dto.unidadDeMedida() : "")
        .setEstadoDonacion(dto.estadoDonacion() != null ? dto.estadoDonacion() : "")
        .setFechaRegistro(dto.fechaRegistro() != null ? dto.fechaRegistro().toString() : "");

    if (dto.lote() != null) {
      builder.setLote(mapLoteToProto(dto.lote()));
    }

    return builder.build();
  }

  public EntregaResponseProto mapToProto(EntregaResponse e) {
    EntregaResponseProto.Builder builder = EntregaResponseProto.newBuilder()
        .setDonacionId(e.donacionId());

    if (e.contactoDonante() != null) {
      builder.setContactoDonante(mapContactoToProto(e.contactoDonante()));
    }
    if (e.contactoEntidad() != null) {
      builder.setContactoEntidad(mapContactoToProto(e.contactoEntidad()));
    }
    if (e.idDonanteHumano() != null) {
      builder.setIdDonanteHumano(e.idDonanteHumano());
    }
    if (e.idDonanteJuridico() != null) {
      builder.setIdDonanteJuridico(e.idDonanteJuridico());
    }
    if (e.idEntidad() != null) {
      builder.setIdEntidad(e.idEntidad());
    }
    if (e.ubicacion() != null) {
      builder.setUbicacion(UbicacionProto.newBuilder()
          .setLatitud(e.ubicacion().latitud() != null ? e.ubicacion().latitud() : 0.0)
          .setLongitud(e.ubicacion().longitud() != null ? e.ubicacion().longitud() : 0.0)
          .build());
    }
    if (e.direccion() != null) {
      builder.setDireccion(DireccionProto.newBuilder()
          .setCalle(e.direccion().calle() != null ? e.direccion().calle() : "")
          .setAltura(e.direccion().altura() != null ? e.direccion().altura() : 0)
          .setCiudad(e.direccion().ciudad() != null ? e.direccion().ciudad() : "")
          .setProvincia(e.direccion().provincia() != null ? e.direccion().provincia() : "")
          .setPais(e.direccion().pais() != null ? e.direccion().pais() : "")
          .build());
    }
    if (e.volumen() != null) {
      builder.setVolumen(e.volumen());
    }
    if (e.peso() != null) {
      builder.setPeso(e.peso());
    }

    return builder.build();
  }

  private LoteDeDonacionProto mapLoteToProto(LoteDeDonacionDTO lote) {
    LoteDeDonacionProto.Builder builder = LoteDeDonacionProto.newBuilder()
        .setIdLote(lote.id() != null ? lote.id() : 0L)
        .setDescripcion(lote.descripcion() != null ? lote.descripcion() : "");

    if (lote.idDonanteHumano() != null) {
      builder.setIdDonanteHumano(lote.idDonanteHumano());
    }
    if (lote.idDonanteJuridico() != null) {
      builder.setIdDonanteJuridico(lote.idDonanteJuridico());
    }

    return builder.build();
  }

  private ContactoEntregaProto mapContactoToProto(ContactoEntregaDTO c) {
    ContactoEntregaProto.Builder builder = ContactoEntregaProto.newBuilder()
        .setId(c.id() != null ? c.id() : 0L)
        .setTipoContacto(c.tipoContacto() != null ? c.tipoContacto() : "")
        .setAlias(c.alias() != null ? c.alias() : "");

    if (c.contacto() != null) {
      builder.setContacto(MedioContactoProto.newBuilder()
          .setTipo(c.contacto().tipo() != null ? c.contacto().tipo() : "")
          .setValor(c.contacto().valor() != null ? c.contacto().valor() : "")
          .build());
    }
    return builder.build();
  }

}
