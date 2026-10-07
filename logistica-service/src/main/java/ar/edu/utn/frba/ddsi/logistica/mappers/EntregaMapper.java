package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.FotoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.DonacionEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.RegistroEstadoEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.ContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.MedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.TipoContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.RegistroEstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class EntregaMapper {
  public EntregaResponse toResponse(Entrega entrega){
    return new EntregaResponse(
        entrega.getId().toString(),
        toDto(entrega.getDestino().getUbicacion()),
        toDto(entrega.getDestino()),
        entrega.obtenerDonaciones().stream().map(this::toDto).toList(),
        this.toDto(entrega.getPeso()),
        this.toDto(entrega.getVolumen()),
        entrega.obtenerHistorialEstadosEntrega().stream().map(this::toDto).toList()
    );
  }

  public ContactoDTO toDto(Contacto contacto){
    return new ContactoDTO(
            contacto.getContactoId(),
            contacto.getTipoContacto().toString(),
            contacto.getAlias(),
            this.toDto(contacto.getMedioContacto()));
  }

  public MedioContactoDTO toDto(MedioContacto contacto){
    return new MedioContactoDTO(String.valueOf(contacto.getTipo()),contacto.getValor());
  }

  public FotoDTO toDto(Foto foto) {
    if (foto == null) return null;
    return new FotoDTO(foto.getUrl(), foto.getDescripcion());
  }

  public RegistroEstadoEntregaDTO toDto(RegistroEstadoEntrega registroEstadoEntrega) {
    return new RegistroEstadoEntregaDTO(
        String.valueOf(registroEstadoEntrega.getEstadoEntrega()),
        registroEstadoEntrega.getFechaInicio(),
        registroEstadoEntrega.getFechaFin(),
        registroEstadoEntrega.getMotivo()
    );
  }
  private DonacionDTO toDto(Donacion donacion){
    return new DonacionDTO(
        donacion.getId(),
        this.toDto(donacion.getDonante()),
        this.toDto(donacion.getEntidadBeneficiaria()),
        this.toDto(donacion.getPeso()),
        this.toDto(donacion.getVolumen()),
        this.toDto(donacion.getFoto())
    );
  }


  private MedidaDTO toDto(Medida medida){
    return new MedidaDTO(
        medida.getValor(),
        medida.getUnidad().toString()
    );
  }

  public DireccionDTO toDto(Direccion direccion){
    return new DireccionDTO(
        direccion.getCalle(),
        direccion.getAltura(),
        direccion.getCiudad(),
        direccion.getProvincia(),
        direccion.getPais()
    );
  }

  public UbicacionDTO toDto(Ubicacion ubicacion){
    return new UbicacionDTO(
        ubicacion.getLatitud(),
        ubicacion.getLongitud()
    );
  }

  public Direccion toEntity(DireccionDTO direccion, UbicacionDTO ubicacion){
    return new Direccion(this.toEntity(ubicacion),
        direccion.calle(),
        direccion.altura(),
        direccion.ciudad(),
        direccion.provincia(),
        direccion.pais());
  }

  public Ubicacion toEntity(UbicacionDTO ubicacion){
    return new Ubicacion(ubicacion.latitud(), ubicacion.longitud());
  }

  public Map<Ubicacion, Donacion> toEntityUbicacionDonacion(DonacionEntregaDTO entrega) {
    Donacion donacion = new Donacion(entrega.donacionId()
      , this.toEntity(entrega.contactoDonante())
      , this.toEntity(entrega.contactoEntidad())
      , entrega.idEntidad()
      , new Medida(entrega.peso(), Unidad.KILOGRAMOS),
      new Medida(entrega.volumen(), Unidad.METROS_CUBICOS)
    );

    if (entrega.idDonanteHumano() != null) {
      donacion.setIdDonanteHumano(entrega.idDonanteHumano());
    } else {
      donacion.setIdDonanteJuridico(entrega.idDonanteJuridico());
    }

    return Map.of(
        this.toEntity(entrega.ubicacion()),
        donacion
    );
  }


  public Contacto toEntity(ContactoDTO contacto){
    return new Contacto(
            TipoContacto.valueOf(contacto.tipoContacto()),
            contacto.id(),
            contacto.alias(),
            this.toEntity(contacto.contacto()));
  }

  public MedioContacto toEntity(MedioContactoDTO contacto){
    return new MedioContacto(TipoMedioContacto.valueOf(contacto.tipo()),contacto.valor());
  }

  public EntregaDTO toDto(Entrega entrega){
    return new EntregaDTO(
        entrega.getId().toString(),
        this.toResponse(entrega.getDestino().getUbicacion()),
        this.toResponse(entrega.getDestino()),
        entrega.getVolumen().getValor(),
        entrega.getPeso().getValor()
    );
  }

  public DireccionDTO toResponse(Direccion direccion){
    return new DireccionDTO(
        direccion.getCalle(),
        direccion.getAltura(),
        direccion.getCiudad(),
        direccion.getProvincia(),
        direccion.getPais()
    );
  }
  public UbicacionDTO toResponse(Ubicacion ubicacion){
    return new UbicacionDTO(
        ubicacion.getLatitud(),
        ubicacion.getLongitud()
    );
  }

}
