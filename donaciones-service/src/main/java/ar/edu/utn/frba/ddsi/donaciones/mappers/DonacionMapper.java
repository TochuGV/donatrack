package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.EstadoDeUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DonacionMapper {

  public DonacionResponse toResponse(DonacionSegmentada donacion) {
    return new DonacionResponse(
        donacion.getId(),
        this.toDTO(donacion.getLoteDonacion()),
        donacion.getSubCategoria().getCategoria().getNombre(),
        donacion.getSubCategoria().getNombre(),
        this.toDTO(donacion.getFoto()),
        donacion.obtenerFechaVencimiento(),
        donacion.obtenerEstadoDeUso() != null ? donacion.obtenerEstadoDeUso().toString() : null,
        donacion.obtenerCantidadTotal(),
        donacion.obtenerUnidadDePeso().toString(),
        donacion.getHistorialEstadosDonacion().getLast().getEstadoDonacion().toString(),
        donacion.getHistorialEstadosDonacion().getFirst().getFechaDeRegistro()
    );
  }

  public LoteDeDonacionDTO toDTO(LoteDeDonacion loteDeDonacion) { // No se puede renombrar a 'toResponse'.
    return new LoteDeDonacionDTO(
        loteDeDonacion.getId(),
        loteDeDonacion.getDescripcion(),
        loteDeDonacion.getDonanteHumano() != null ? loteDeDonacion.getDonanteHumano().getId() : null,
        loteDeDonacion.getDonanteJuridico() != null ? loteDeDonacion.getDonanteJuridico().getId() : null
    );
  }

  public FotoDTO toDTO(Foto foto) { // No se puede renombrar a 'toResponse'.
    return  foto != null ? new FotoDTO(
      foto.getUrlFoto(),
      foto.getDescripcion()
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
    return new DonacionResponse(
        donacion.getId(),
        null,
        donacion.getSubCategoria().getCategoria().getNombre(),
        donacion.getSubCategoria().getNombre(),
        this.toDTO(donacion.getFoto()),
        donacion.obtenerFechaVencimiento(),
        donacion.obtenerEstadoDeUso() != null ? donacion.obtenerEstadoDeUso().toString() : null,
        donacion.obtenerCantidadTotal(),
        donacion.obtenerUnidadDePeso().toString(),
        donacion.getHistorialEstadosDonacion().getLast().getEstadoDonacion().toString(),
        donacion.getHistorialEstadosDonacion().getFirst().getFechaDeRegistro()
    );
  }
}
