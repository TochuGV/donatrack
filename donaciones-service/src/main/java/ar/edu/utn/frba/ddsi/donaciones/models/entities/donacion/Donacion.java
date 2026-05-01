package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Donacion {
  @Setter
  private Long idDonacion;
  private List<ItemBien> bienes;
  //private String descripcion;
  private SubCategoria subCategoria;
  @Setter
  private EstadoDonacion estadoDonacion;
  private PersonaDonante donante;
  private List<RegistroEstadoDonacion> historialEstadosDonacion;

  //bienes ya filtrados por subcategoria
  public Donacion(List<ItemBien> bienes, SubCategoria subCategoria, PersonaDonante donante) {
    this.bienes = bienes;
    this.subCategoria = subCategoria;
    this.donante = donante;
    this.estadoDonacion = EstadoDonacion.DISPONIBLE;
    this.historialEstadosDonacion = new ArrayList<>();
    this.historialEstadosDonacion.add(new RegistroEstadoDonacion(
            EstadoDonacion.DISPONIBLE,
            LocalDateTime.now(),
            null,
            "Donacion registrada"
            // agregar motivo de alguna forma por parametro, despues se hace
            //TODO
    ));
  }
}