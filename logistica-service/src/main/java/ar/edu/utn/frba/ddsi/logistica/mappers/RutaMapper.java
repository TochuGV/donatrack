package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.ChoferDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.FotoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.RegistroEstadoEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.ContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.ParadaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RegistroEstadoRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.MedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.RegistroEstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.RegistroEstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class RutaMapper {

  public Ruta toEntity(RoutingResponse.Route ruta, Camion camion, List<Entrega> entregas, RequestIdRuta requestId) {
    List<Parada> paradas = IntStream.range(0, ruta.stops().size())
        .mapToObj(index -> toEntity(ruta.stops().get(index), entregas.get(index)))
        .toList();

    return new Ruta(
        paradas,
        camion,
        new Medida(ruta.totalDistanceKm() * 1000, Unidad.METROS),
        ruta.totalDurationMins(),
        LocalDateTime.ofInstant(ruta.estimatedStartTime(), ZoneOffset.UTC),
        LocalDateTime.ofInstant(ruta.estimatedEndTime(), ZoneOffset.UTC),
        requestId
    );
  }

  public Parada toEntity(RoutingResponse.Stop paradaDTO, Entrega entrega) {
    return new Parada(
        paradaDTO.stopNumber(),
        LocalDateTime.ofInstant(paradaDTO.estimatedArrivalTime(), ZoneOffset.UTC),
        entrega
    );
  }

  public RutaResponse toResponse(Ruta ruta) {
    return new RutaResponse(
        ruta.getId().toHexString(),
        ruta.getParadas().stream().map(this::toDto).toList(),
        ruta.obtenerHistorialEstadosRuta().stream().map(this::toDto).toList(),
        this.toResponse(ruta.getCamionAsociado()),
        this.toDto(ruta.getDistancia()),
        ruta.getDuracionEnMinutos(),
        ruta.getTiempoInicioEstimado(),
        ruta.getTiempoFinalEstimado()
    );
  }

  public RegistroEstadoRutaDTO toDto(RegistroEstadoRuta registroEstadoRuta) {
    return new RegistroEstadoRutaDTO(
        String.valueOf(registroEstadoRuta.getEstadoRuta()),
        registroEstadoRuta.getFechaInicio(),
        registroEstadoRuta.getFechaFin()
    );
  }

  public ParadaDTO toDto(Parada parada){
    return new ParadaDTO(
        parada.getNumero(),
        parada.getHoraDeLlegada(),
        this.toResponse(parada.getEntregaAsociada())
    );
  }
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

  private CamionResponse toResponse(Camion camion){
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

  private MedidaDTO toDto(Medida medida){
    if (medida == null) return null;
    return new MedidaDTO(
        medida.getValor(),
        medida.getUnidad() != null ? medida.getUnidad().toString() : null
    );
  }

  private ChoferDTO toDto(Chofer chofer){
    return new ChoferDTO(
        chofer.getNombre(),
        chofer.getApellido()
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

}
