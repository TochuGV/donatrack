package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DonacionRecibidaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.RegistroEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.EstadoDeUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;

@Component
public class DonacionMapper {
  private static final Set<EstadoDonacion> ESTADOS_CON_ENTIDAD = Set.of(
      EstadoDonacion.ASIGNACION_REALIZADA,
      EstadoDonacion.LISTA_PARA_ENTREGAR,
      EstadoDonacion.EN_TRASLADO,
      EstadoDonacion.ENTREGADA,
      EstadoDonacion.ENTREGA_FALLIDA);

  public DonacionResponse toResponse(DonacionSegmentada donacion) {
    Medida peso = donacion.obtenerPeso();
    Double valorPeso = peso != null ? peso.getValor() : null;
    Unidad unidadPeso = donacion.obtenerUnidadDePeso();

    return new DonacionResponse(
        donacion.getId(),
        this.toDTO(donacion.getLoteDonacion()),
        donacion.getSubCategoria().getCategoria().getNombre(),
        donacion.getSubCategoria().getNombre(),
        this.toDTO(donacion.obtenerFoto()),
        donacion.obtenerFechaVencimiento(),
        donacion.obtenerEstadoDeUso() != null ? donacion.obtenerEstadoDeUso().toString() : null,
        donacion.obtenerCantidadTotal(),
        valorPeso,
        unidadPeso != null ? unidadPeso.toString() : null,
        donacion.getHistorialEstadosDonacion().getLast().getEstadoDonacion().toString(),
        donacion.getHistorialEstadosDonacion().getFirst().getFechaDeRegistro(),
        this.obtenerEntidadAsignada(donacion)
    );
  }

  public DonacionRecibidaResponse toDonacionRecibidaResponse(DonacionSegmentada donacion) {
    Subcategoria subcategoria = donacion.getSubCategoria();
    Categoria categoria = subcategoria != null ? subcategoria.getCategoria() : null;
    Unidad unidad = donacion.obtenerUnidadDePeso();

    return new DonacionRecibidaResponse(
        donacion.getId(),
        categoria != null ? categoria.getNombre() : null,
        categoria != null && categoria.getTipoDeProducto() != null
            ? categoria.getTipoDeProducto().name()
            : null,
        subcategoria != null ? subcategoria.getNombre() : null,
        donacion.obtenerCantidadTotal(),
        unidad != null ? unidad.name() : null,
        obtenerFechaEntrega(donacion),
        this.toDTO(donacion.obtenerFoto())
    );
  }

  private LocalDate obtenerFechaEntrega(DonacionSegmentada donacion) {
    if (donacion.getHistorialEstadosDonacion() == null || donacion.getHistorialEstadosDonacion().isEmpty()) {
      return null;
    }
    return donacion.getHistorialEstadosDonacion().stream()
        .filter(h -> h != null && h.getEstadoDonacion() == EstadoDonacion.ENTREGADA && h.getFechaDeFinalizacion() == null)
        .map(RegistroEstadoDonacion::getFechaDeRegistro)
        .filter(Objects::nonNull)
        .map(java.time.LocalDateTime::toLocalDate)
        .findFirst()
        .orElseGet(() -> {
          RegistroEstadoDonacion actual = donacion.estadoActual();
          return actual != null && actual.getFechaDeRegistro() != null
              ? actual.getFechaDeRegistro().toLocalDate()
              : null;
        });
  }

  private EntidadBeneficiariaDTO obtenerEntidadAsignada(DonacionSegmentada donacion) {
    EstadoDonacion estadoActual = donacion.estadoActual().getEstadoDonacion();
    return ESTADOS_CON_ENTIDAD.contains(estadoActual)
        ? this.toDTO(donacion.obtenerEntidadAsignada())
        : null;
  }

  private EntidadBeneficiariaDTO toDTO(EntidadBeneficiaria entidadBeneficiaria) {
    return entidadBeneficiaria == null ? null
        : new EntidadBeneficiariaDTO(entidadBeneficiaria.getId(), entidadBeneficiaria.getRazonSocial());
  }

  public LoteDeDonacionDTO toDTO(LoteDeDonacion loteDeDonacion) { // No se puede renombrar a 'toResponse'.
    String nombreDonante = null;
    if (loteDeDonacion.getDonanteHumano() != null) {
      // Protección de datos personales (Ley 25.326): anonimización parcial para personas humanas (Nombre + Inicial)
      String nombre = loteDeDonacion.getDonanteHumano().getNombre();
      String apellido = loteDeDonacion.getDonanteHumano().getApellido();
      String inicial = (apellido != null && !apellido.isBlank()) ? apellido.substring(0, 1).toUpperCase() + "." : "";
      nombreDonante = (nombre != null ? nombre : "") + (inicial.isEmpty() ? "" : " " + inicial);
    } else if (loteDeDonacion.getDonanteJuridico() != null) {
      nombreDonante = loteDeDonacion.getDonanteJuridico().getRazonSocial();
    }
    return new LoteDeDonacionDTO(
        loteDeDonacion.getId(),
        loteDeDonacion.getDescripcion(),
        loteDeDonacion.getDonanteHumano() != null ? loteDeDonacion.getDonanteHumano().getId() : null,
        loteDeDonacion.getDonanteJuridico() != null ? loteDeDonacion.getDonanteJuridico().getId() : null,
        nombreDonante
    );
  }

  public FotoDTO toDTO(Foto foto) { // No se puede renombrar a 'toResponse'.
    return  foto != null ? new FotoDTO(
      foto.getUrlFoto(),
      foto.getDescripcionFoto()
    ) : null;
  }

  public LoteDeDonacionResponse toResponse(LoteDeDonacion loteDeDonacion) {
    return new LoteDeDonacionResponse(
        loteDeDonacion.getId(),
        loteDeDonacion.getDescripcion(),
        loteDeDonacion.getDonanteHumano() != null ? loteDeDonacion.getDonanteHumano().getId() : null,
        loteDeDonacion.getDonanteJuridico() != null ? loteDeDonacion.getDonanteJuridico().getId() : null,
        loteDeDonacion.getDonacionesSegmentadas()
            .stream()
            .map(this::toResponseDonacionLote)
            .toList()
    );
  }

  public ItemBien toEntity(ItemBienDTO itemRequest, Subcategoria subcategoria) {
    String descripcion = itemRequest.descripcion();
    LocalDate fechaDeVencimiento = itemRequest.fechaDeVencimiento() != null
        ? itemRequest.fechaDeVencimiento()
        : null;
    EstadoDeUso estadoDeUso = itemRequest.estadoFisico() != null ? EstadoDeUso.valueOf(itemRequest.estadoFisico()) : null;
    Foto foto = itemRequest.urlFoto() != null
        ? new Foto(itemRequest.urlFoto(), itemRequest.descripcionFoto())
        : null;
    Medida ancho = new Medida(itemRequest.ancho(), Unidad.CENTIMETROS); //TODO: Verificar si dejamos CENTIMETROS o cambiar a METROS
    Medida largo = new Medida(itemRequest.largo(), Unidad.CENTIMETROS);
    Medida altura = new Medida(itemRequest.altura(), Unidad.CENTIMETROS);
    Medida peso = new Medida(itemRequest.peso(), Unidad.KILOGRAMOS);
    Bien bien = new Bien(subcategoria, descripcion, fechaDeVencimiento, estadoDeUso, foto, largo, ancho, altura, peso);

    return new ItemBien(
        bien,
        itemRequest.cantidad()
    );
  }

  private DonacionResponse toResponseDonacionLote (DonacionSegmentada donacion){
    Medida peso = donacion.obtenerPeso();
    Double valorPeso = peso != null ? peso.getValor() : null;
    Unidad unidadPeso = donacion.obtenerUnidadDePeso();

    return new DonacionResponse(
        donacion.getId(),
        null,
        donacion.getSubCategoria().getCategoria().getNombre(),
        donacion.getSubCategoria().getNombre(),
        this.toDTO(donacion.obtenerFoto()),
        donacion.obtenerFechaVencimiento(),
        donacion.obtenerEstadoDeUso() != null ? donacion.obtenerEstadoDeUso().toString() : null,
        donacion.obtenerCantidadTotal(),
        valorPeso,
        unidadPeso != null ? unidadPeso.toString() : null,
        donacion.getHistorialEstadosDonacion().getLast().getEstadoDonacion().toString(),
        donacion.getHistorialEstadosDonacion().getFirst().getFechaDeRegistro(),
        this.obtenerEntidadAsignada(donacion)
    );
  }
}
