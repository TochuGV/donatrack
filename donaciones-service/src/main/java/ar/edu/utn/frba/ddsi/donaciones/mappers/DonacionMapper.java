package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.EstadoDeUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.UnidadDeMedida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DonacionMapper {
  public DonacionResponse toResponse(DonacionSegmentada donacion){
  return  new DonacionResponse(
      donacion.getIdDonacion(),
      donacion.getSubCategoria().getNombre(),
      donacion.obtenerCantidadTotal(),
      donacion.obtenerUnidadDeMedida().toString(),
      donacion.getHistorialEstadosDonacion().getLast().getEstadoDonacion().toString(),
      donacion.getHistorialEstadosDonacion().getFirst().getFechaDeRegistro()
    );
  }

  public ItemBien toItemBien(ItemBienDTO itemRequest, Subcategoria subcategoria){
    String descripcion = itemRequest.descripcion();
    LocalDate fechaDeVencimiento = itemRequest.fechaDeVencimiento() != null
            ? itemRequest.fechaDeVencimiento()
            : null;
    EstadoDeUso estadoDeUso = itemRequest.estadoFisico() != null ? EstadoDeUso.valueOf(itemRequest.estadoFisico()) : null;
    Foto foto = itemRequest.urlFoto() != null
            ? new Foto(itemRequest.urlFoto(), itemRequest.descripcionFoto())
            : null;
    UnidadDeMedida unidadDeMedida = UnidadDeMedida.valueOf(itemRequest.unidadDeMedida());
    Bien bien = new Bien(subcategoria, descripcion, fechaDeVencimiento, estadoDeUso, foto);

    return new ItemBien(
            bien,
            itemRequest.cantidad(),
            unidadDeMedida
    );

  }
}
